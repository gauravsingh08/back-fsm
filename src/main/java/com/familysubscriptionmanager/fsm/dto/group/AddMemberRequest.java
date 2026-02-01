package com.familysubscriptionmanager.fsm.dto.group;

import com.familysubscriptionmanager.fsm.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AddMemberRequest {

    @NotBlank(message = "Email is required")
    @Email
    private String email;

    @NotNull(message = "Role is required")
    private Role role;

    private List<String> accessSetIds;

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
        this.accessSetIds = accessSetIds;
    }
}
