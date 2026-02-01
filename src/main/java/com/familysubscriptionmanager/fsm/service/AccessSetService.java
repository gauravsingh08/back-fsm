package com.familysubscriptionmanager.fsm.service;

import com.familysubscriptionmanager.fsm.dto.accessset.AccessSetRequest;
import com.familysubscriptionmanager.fsm.dto.accessset.AccessSetResponse;
import com.familysubscriptionmanager.fsm.dto.accessset.AssignCredentialsRequest;
import com.familysubscriptionmanager.fsm.exception.BadRequestException;
import com.familysubscriptionmanager.fsm.exception.ForbiddenException;
import com.familysubscriptionmanager.fsm.exception.ResourceNotFoundException;
import com.familysubscriptionmanager.fsm.model.AccessSet;
import com.familysubscriptionmanager.fsm.model.Credential;
import com.familysubscriptionmanager.fsm.model.GroupMember;
import com.familysubscriptionmanager.fsm.model.Role;
import com.familysubscriptionmanager.fsm.repository.AccessSetRepository;
import com.familysubscriptionmanager.fsm.repository.CredentialRepository;
import com.familysubscriptionmanager.fsm.repository.GroupMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccessSetService {

    private final AccessSetRepository accessSetRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final CredentialRepository credentialRepository;

    public AccessSetService(AccessSetRepository accessSetRepository,
                            GroupMemberRepository groupMemberRepository,
                            CredentialRepository credentialRepository) {
        this.accessSetRepository = accessSetRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.credentialRepository = credentialRepository;
    }

    private void requireAdmin(String userId, String groupId) {
        GroupMember member = groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
        if (member.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Admin role required");
        }
    }

    @Transactional
    public AccessSetResponse create(String userId, String groupId, AccessSetRequest request) {
        requireAdmin(userId, groupId);
        if (accessSetRepository.existsByGroupIdAndName(groupId, request.getName())) {
            throw new BadRequestException("Access set with this name already exists");
        }
        AccessSet as = new AccessSet(groupId, request.getName());
        as = accessSetRepository.save(as);
        return toResponse(as);
    }

    public List<AccessSetResponse> listByGroup(String userId, String groupId) {
        requireAdmin(userId, groupId);
        return accessSetRepository.findByGroupId(groupId).stream().map(this::toResponse).toList();
    }

    public AccessSetResponse get(String userId, String groupId, String accessSetId) {
        requireAdmin(userId, groupId);
        AccessSet as = accessSetRepository.findById(accessSetId)
                .orElseThrow(() -> new ResourceNotFoundException("AccessSet", accessSetId));
        if (!as.getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("AccessSet", accessSetId);
        }
        return toResponse(as);
    }

    @Transactional
    public AccessSetResponse updateCredentials(String userId, String groupId, String accessSetId,
                                               AssignCredentialsRequest request) {
        requireAdmin(userId, groupId);
        AccessSet as = accessSetRepository.findById(accessSetId)
                .orElseThrow(() -> new ResourceNotFoundException("AccessSet", accessSetId));
        if (!as.getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("AccessSet", accessSetId);
        }
        List<String> ids = request.getCredentialIds() != null ? request.getCredentialIds() : List.of();
        for (String credId : ids) {
            Credential c = credentialRepository.findById(credId)
                    .orElseThrow(() -> new BadRequestException("Credential not found: " + credId));
            if (!c.getGroupId().equals(groupId)) {
                throw new BadRequestException("Credential not in group: " + credId);
            }
            if (c.getCreatedBy() == null || !c.getCreatedBy().equals(userId)) {
                throw new ForbiddenException("Only the credential owner can assign it to an access set");
            }
        }
        as.setCredentialIds(new ArrayList<>(ids));
        as = accessSetRepository.save(as);
        return toResponse(as);
    }

    @Transactional
    public void delete(String userId, String groupId, String accessSetId) {
        requireAdmin(userId, groupId);
        AccessSet as = accessSetRepository.findById(accessSetId)
                .orElseThrow(() -> new ResourceNotFoundException("AccessSet", accessSetId));
        if (!as.getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("AccessSet", accessSetId);
        }
        accessSetRepository.delete(as);
        for (GroupMember m : groupMemberRepository.findByGroupId(groupId)) {
            m.getAccessSetIds().remove(accessSetId);
            groupMemberRepository.save(m);
        }
    }

    private AccessSetResponse toResponse(AccessSet as) {
        AccessSetResponse r = new AccessSetResponse();
        r.setId(as.getId());
        r.setGroupId(as.getGroupId());
        r.setName(as.getName());
        r.setCredentialIds(as.getCredentialIds());
        return r;
    }
}
