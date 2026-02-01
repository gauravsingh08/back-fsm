package com.familysubscriptionmanager.fsm.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Pending invite by email. When a user signs up with this email, they are added to the group.
 */
@Document(collection = "group_invites")
@CompoundIndex(name = "groupId_email_unique", def = "{'groupId': 1, 'email': 1}", unique = true)
public class GroupInvite {

    @Id
    private String id;
    private String groupId;
    private String email;
    private Role role;
    private List<String> accessSetIds = new ArrayList<>();
    private Instant createdAt;

    public GroupInvite() {
    }

    public GroupInvite(String groupId, String email, Role role, List<String> accessSetIds) {
        this.groupId = groupId;
        this.email = email;
        this.role = role;
        this.accessSetIds = accessSetIds != null ? accessSetIds : new ArrayList<>();
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
        this.accessSetIds = accessSetIds != null ? accessSetIds : new ArrayList<>();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
