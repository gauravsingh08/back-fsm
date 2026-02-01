package com.familysubscriptionmanager.fsm.dto.group;

import jakarta.validation.constraints.NotBlank;

public class GroupRequest {

    @NotBlank(message = "Group name is required")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
