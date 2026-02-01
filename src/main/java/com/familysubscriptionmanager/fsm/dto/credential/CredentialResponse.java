package com.familysubscriptionmanager.fsm.dto.credential;

import com.familysubscriptionmanager.fsm.model.CredentialVisibility;

public class CredentialResponse {

    private String id;
    private String groupId;
    private String name;
    private String username;       // plain or masked
    private String password;      // plain or masked; never log
    private CredentialVisibility visibility;
    private String createdBy;
    private String createdByEmail;   // for "Owned by: <User Name>"
    private String otpOwnerUserId;
    private String otpOwnerEmail;   // for display

    public CredentialResponse() {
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

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedByEmail() {
        return createdByEmail;
    }

    public void setCreatedByEmail(String createdByEmail) {
        this.createdByEmail = createdByEmail;
    }

    public String getOtpOwnerUserId() {
        return otpOwnerUserId;
    }

    public void setOtpOwnerUserId(String otpOwnerUserId) {
        this.otpOwnerUserId = otpOwnerUserId;
    }

    public String getOtpOwnerEmail() {
        return otpOwnerEmail;
    }

    public void setOtpOwnerEmail(String otpOwnerEmail) {
        this.otpOwnerEmail = otpOwnerEmail;
    }
}
