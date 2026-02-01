package com.familysubscriptionmanager.fsm.dto.accessset;

import java.util.List;

public class AccessSetResponse {

    private String id;
    private String groupId;
    private String name;
    private List<String> credentialIds;

    public AccessSetResponse() {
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
        this.credentialIds = credentialIds;
    }
}
