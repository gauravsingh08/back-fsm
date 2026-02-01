package com.familysubscriptionmanager.fsm.dto.group;

import com.familysubscriptionmanager.fsm.model.Role;

import java.util.List;

public class GroupMemberDto {

    private String id;
    private String userId;
    private String groupId;
    private Role role;
    private List<String> accessSetIds;
    private String memberEmail; // populated when listing members
    /** ACTIVE = real member, PENDING = invited by email, not signed up yet */
    private String status;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public List<String> getAccessSetIds() {
        return accessSetIds;
    }

    public void setAccessSetIds(List<String> accessSetIds) {
        this.accessSetIds = accessSetIds;
    }

    public String getMemberEmail() {
        return memberEmail;
    }

    public void setMemberEmail(String memberEmail) {
        this.memberEmail = memberEmail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
