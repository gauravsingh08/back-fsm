package com.familysubscriptionmanager.fsm.dto.credential;

import com.familysubscriptionmanager.fsm.model.CredentialVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CredentialRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    @NotNull(message = "Visibility is required")
    private CredentialVisibility visibility;

    /** Optional; defaults to createdBy (current user) when creating. */
    private String otpOwnerUserId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public CredentialVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(CredentialVisibility visibility) {
        this.visibility = visibility;
    }

    public String getOtpOwnerUserId() {
        return otpOwnerUserId;
    }

    public void setOtpOwnerUserId(String otpOwnerUserId) {
        this.otpOwnerUserId = otpOwnerUserId;
    }
}
