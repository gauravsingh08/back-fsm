package com.familysubscriptionmanager.fsm.dto.accessset;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AssignAccessSetsRequest {

    @NotNull(message = "Access set IDs are required")
    private List<String> accessSetIds;

    public List<String> getAccessSetIds() {
        return accessSetIds;
    }

    public void setAccessSetIds(List<String> accessSetIds) {
        this.accessSetIds = accessSetIds;
    }
}
