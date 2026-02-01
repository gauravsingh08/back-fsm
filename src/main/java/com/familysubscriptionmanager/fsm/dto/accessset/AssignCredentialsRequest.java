package com.familysubscriptionmanager.fsm.dto.accessset;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AssignCredentialsRequest {

    @NotNull(message = "Credential IDs are required")
    private List<String> credentialIds;

    public List<String> getCredentialIds() {
        return credentialIds;
    }

    public void setCredentialIds(List<String> credentialIds) {
        this.credentialIds = credentialIds;
    }
}
