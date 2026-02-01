package com.familysubscriptionmanager.fsm.service;

import com.familysubscriptionmanager.fsm.dto.group.AddMemberRequest;
import com.familysubscriptionmanager.fsm.dto.group.GroupMemberDto;
import com.familysubscriptionmanager.fsm.dto.group.GroupRequest;
import com.familysubscriptionmanager.fsm.dto.group.GroupResponse;
import com.familysubscriptionmanager.fsm.exception.BadRequestException;
import com.familysubscriptionmanager.fsm.exception.ForbiddenException;
import com.familysubscriptionmanager.fsm.exception.ResourceNotFoundException;
import com.familysubscriptionmanager.fsm.model.*;
import com.familysubscriptionmanager.fsm.repository.*;
import com.familysubscriptionmanager.fsm.model.Group;
import com.familysubscriptionmanager.fsm.model.GroupMember;
import com.familysubscriptionmanager.fsm.model.Role;
import com.familysubscriptionmanager.fsm.model.User;
import com.familysubscriptionmanager.fsm.repository.*;
import com.familysubscriptionmanager.fsm.model.GroupInvite;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupInviteRepository groupInviteRepository;
    private final UserRepository userRepository;
    private final AccessSetRepository accessSetRepository;
    private final CredentialRepository credentialRepository;

    public GroupService(GroupRepository groupRepository, GroupMemberRepository groupMemberRepository,
                        GroupInviteRepository groupInviteRepository, UserRepository userRepository,
                        AccessSetRepository accessSetRepository, CredentialRepository credentialRepository) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.groupInviteRepository = groupInviteRepository;
        this.userRepository = userRepository;
        this.accessSetRepository = accessSetRepository;
        this.credentialRepository = credentialRepository;
    }

    private void requireAdmin(String userId, String groupId) {
        GroupMember member = groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
        if (member.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Admin role required");
        }
    }

    private void requireMember(String userId, String groupId) {
        groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
    }

    @Transactional
    public GroupResponse createGroup(String userId, GroupRequest request) {
        Group group = new Group(request.getName(), userId);
        group = groupRepository.save(group);
        GroupMember admin = new GroupMember(userId, group.getId(), Role.ADMIN);
        groupMemberRepository.save(admin);
        return toResponse(group);
    }

    public List<GroupResponse> getGroupsForUser(String userId) {
        List<GroupMember> memberships = groupMemberRepository.findByUserId(userId);
        List<String> groupIds = memberships.stream().map(GroupMember::getGroupId).distinct().toList();
        if (groupIds.isEmpty()) return List.of();
        return groupRepository.findAllById(groupIds).stream().map(this::toResponse).toList();
    }

    public GroupResponse getGroup(String userId, String groupId) {
        requireMember(userId, groupId);
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", groupId));
        return toResponse(group);
    }

    @Transactional
    public void deleteGroup(String userId, String groupId) {
        requireAdmin(userId, groupId);
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFoundException("Group", groupId);
        }
        credentialRepository.deleteByGroupId(groupId);
        accessSetRepository.deleteByGroupId(groupId);
        groupInviteRepository.deleteByGroupId(groupId);
        groupMemberRepository.deleteByGroupId(groupId);
        groupRepository.deleteById(groupId);
    }

    public List<GroupMemberDto> getMembers(String userId, String groupId) {
        requireAdmin(userId, groupId);
        List<GroupMemberDto> result = new ArrayList<>();
        List<GroupMember> members = groupMemberRepository.findByGroupId(groupId);
        for (GroupMember m : members) {
            GroupMemberDto dto = toMemberDto(m);
            dto.setStatus("ACTIVE");
            userRepository.findById(m.getUserId()).ifPresent(u -> dto.setMemberEmail(u.getEmail()));
            result.add(dto);
        }
        List<GroupInvite> invites = groupInviteRepository.findByGroupId(groupId);
        for (GroupInvite inv : invites) {
            GroupMemberDto dto = new GroupMemberDto();
            dto.setId(inv.getId());
            dto.setUserId(null);
            dto.setGroupId(inv.getGroupId());
            dto.setRole(inv.getRole());
            dto.setAccessSetIds(inv.getAccessSetIds());
            dto.setMemberEmail(inv.getEmail());
            dto.setStatus("PENDING");
            result.add(dto);
        }
        return result;
    }

    @Transactional
    public GroupMemberDto addMember(String userId, String groupId, AddMemberRequest request) {
        requireAdmin(userId, groupId);
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", groupId));
        String email = request.getEmail().trim().toLowerCase();
        List<String> accessSetIds = request.getAccessSetIds() != null ? request.getAccessSetIds() : List.of();
        for (String asId : accessSetIds) {
            if (!accessSetRepository.existsById(asId) || !accessSetRepository.findById(asId).orElseThrow().getGroupId().equals(groupId)) {
                throw new BadRequestException("Invalid access set: " + asId);
            }
        }
        var existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            User newUser = existingUser.get();
            if (groupMemberRepository.existsByUserIdAndGroupId(newUser.getId(), groupId)) {
                throw new BadRequestException("User is already a member");
            }
            GroupMember member = new GroupMember(newUser.getId(), groupId, request.getRole());
            member.setAccessSetIds(accessSetIds);
            member = groupMemberRepository.save(member);
            GroupMemberDto dto = toMemberDto(member);
            dto.setStatus("ACTIVE");
            dto.setMemberEmail(newUser.getEmail());
            return dto;
        }
        if (groupInviteRepository.existsByGroupIdAndEmail(groupId, email)) {
            throw new BadRequestException("This email is already invited to the group");
        }
        GroupInvite invite = new GroupInvite(groupId, email, request.getRole(), accessSetIds);
        invite = groupInviteRepository.save(invite);
        GroupMemberDto dto = new GroupMemberDto();
        dto.setId(invite.getId());
        dto.setUserId(null);
        dto.setGroupId(invite.getGroupId());
        dto.setRole(invite.getRole());
        dto.setAccessSetIds(invite.getAccessSetIds());
        dto.setMemberEmail(invite.getEmail());
        dto.setStatus("PENDING");
        return dto;
    }

    @Transactional
    public void removeMember(String userId, String groupId, String memberUserId) {
        requireAdmin(userId, groupId);
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", groupId));
        if (group.getAdminId().equals(memberUserId)) {
            throw new BadRequestException("Cannot remove group admin");
        }
        groupMemberRepository.deleteByUserIdAndGroupId(memberUserId, groupId);
    }

    @Transactional
    public GroupMemberDto updateMemberAccessSets(String userId, String groupId, String memberUserId,
                                                  List<String> accessSetIds) {
        requireAdmin(userId, groupId);
        GroupMember member = groupMemberRepository.findByUserIdAndGroupId(memberUserId, groupId)
                .orElseThrow(() -> new ResourceNotFoundException("GroupMember", memberUserId + "/" + groupId));
        for (String asId : accessSetIds) {
            if (!accessSetRepository.existsById(asId) || !accessSetRepository.findById(asId).orElseThrow().getGroupId().equals(groupId)) {
                throw new BadRequestException("Invalid access set: " + asId);
            }
        }
        member.setAccessSetIds(accessSetIds);
        member = groupMemberRepository.save(member);
        GroupMemberDto dto = toMemberDto(member);
        dto.setStatus("ACTIVE");
        userRepository.findById(member.getUserId()).ifPresent(u -> dto.setMemberEmail(u.getEmail()));
        return dto;
    }

    @Transactional
    public void removeInvite(String userId, String groupId, String inviteId) {
        requireAdmin(userId, groupId);
        GroupInvite invite = groupInviteRepository.findById(inviteId)
                .orElseThrow(() -> new ResourceNotFoundException("Invite", inviteId));
        if (!invite.getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("Invite", inviteId);
        }
        groupInviteRepository.delete(invite);
    }

    private GroupResponse toResponse(Group g) {
        return new GroupResponse(g.getId(), g.getName(), g.getAdminId());
    }

    private GroupMemberDto toMemberDto(GroupMember m) {
        GroupMemberDto dto = new GroupMemberDto();
        dto.setId(m.getId());
        dto.setUserId(m.getUserId());
        dto.setGroupId(m.getGroupId());
        dto.setRole(m.getRole());
        dto.setAccessSetIds(m.getAccessSetIds());
        return dto;
    }
}
