package com.familysubscriptionmanager.fsm.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "group_members")
@CompoundIndex(name = "userId_groupId_unique", def = "{'userId': 1, 'groupId': 1}", unique = true)
public class GroupMember {

    @Id
    private String id;
    private String userId;
    private String groupId;
    private Role role;
    private List<String> accessSetIds = new ArrayList<>();

    public GroupMember() {
    }

    public GroupMember(String userId, String groupId, Role role) {
        this.userId = userId;
        this.groupId = groupId;
        this.role = role;
    }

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
        this.accessSetIds = accessSetIds != null ? accessSetIds : new ArrayList<>();
    }
}
