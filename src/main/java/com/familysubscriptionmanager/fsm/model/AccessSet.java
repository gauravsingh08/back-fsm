package com.familysubscriptionmanager.fsm.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "access_sets")
public class AccessSet {

    @Id
    private String id;
    @Indexed
    private String groupId;
    private String name;
    private List<String> credentialIds = new ArrayList<>();

    public AccessSet() {
    }

    public AccessSet(String groupId, String name) {
        this.groupId = groupId;
        this.name = name;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getCredentialIds() {
        return credentialIds;
    }

    public void setCredentialIds(List<String> credentialIds) {
        this.credentialIds = credentialIds != null ? credentialIds : new ArrayList<>();
    }
}
