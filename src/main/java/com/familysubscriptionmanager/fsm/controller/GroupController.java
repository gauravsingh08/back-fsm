package com.familysubscriptionmanager.fsm.controller;

import com.familysubscriptionmanager.fsm.dto.group.AddMemberRequest;
import com.familysubscriptionmanager.fsm.dto.group.GroupMemberDto;
import com.familysubscriptionmanager.fsm.dto.group.GroupRequest;
import com.familysubscriptionmanager.fsm.dto.group.GroupResponse;
import com.familysubscriptionmanager.fsm.security.AppUserDetails;
import com.familysubscriptionmanager.fsm.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    private String currentUserId(@AuthenticationPrincipal AppUserDetails user) {
        return user.getId();
    }

    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(@AuthenticationPrincipal AppUserDetails user,
                                                      @Valid @RequestBody GroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupService.createGroup(currentUserId(user), request));
    }

    @GetMapping
    public ResponseEntity<List<GroupResponse>> getMyGroups(@AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(groupService.getGroupsForUser(currentUserId(user)));
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<GroupResponse> getGroup(@AuthenticationPrincipal AppUserDetails user,
                                                  @PathVariable String groupId) {
        return ResponseEntity.ok(groupService.getGroup(currentUserId(user), groupId));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<Void> deleteGroup(@AuthenticationPrincipal AppUserDetails user,
                                             @PathVariable String groupId) {
        groupService.deleteGroup(currentUserId(user), groupId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<GroupMemberDto>> getMembers(@AuthenticationPrincipal AppUserDetails user,
                                                            @PathVariable String groupId) {
        return ResponseEntity.ok(groupService.getMembers(currentUserId(user), groupId));
    }

    @PostMapping("/{groupId}/members")
    public ResponseEntity<GroupMemberDto> addMember(@AuthenticationPrincipal AppUserDetails user,
                                                     @PathVariable String groupId,
                                                     @Valid @RequestBody AddMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupService.addMember(currentUserId(user), groupId, request));
    }

    @DeleteMapping("/{groupId}/members/{memberUserId}")
    public ResponseEntity<Void> removeMember(@AuthenticationPrincipal AppUserDetails user,
                                              @PathVariable String groupId,
                                              @PathVariable String memberUserId) {
        groupService.removeMember(currentUserId(user), groupId, memberUserId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{groupId}/members/{memberUserId}/access-sets")
    public ResponseEntity<GroupMemberDto> updateMemberAccessSets(@AuthenticationPrincipal AppUserDetails user,
                                                                  @PathVariable String groupId,
                                                                  @PathVariable String memberUserId,
                                                                  @RequestBody List<String> accessSetIds) {
        return ResponseEntity.ok(groupService.updateMemberAccessSets(currentUserId(user), groupId, memberUserId, accessSetIds));
    }

    @DeleteMapping("/{groupId}/invites/{inviteId}")
    public ResponseEntity<Void> removeInvite(@AuthenticationPrincipal AppUserDetails user,
                                             @PathVariable String groupId,
                                             @PathVariable String inviteId) {
        groupService.removeInvite(currentUserId(user), groupId, inviteId);
        return ResponseEntity.noContent().build();
    }
}
