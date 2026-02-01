package com.familysubscriptionmanager.fsm.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "credentials")
public class Credential {

    @Id
    private String id;
    @Indexed
    private String groupId;
    private String name;
    private String usernameEncrypted;
    private String passwordEncrypted;
    private CredentialVisibility visibility;
    private String createdBy;       // user who added the credential (owner)
    private String otpOwnerUserId;  // defaults to createdBy; OTP requests go here

    public Credential() {
    }

    public Credential(String groupId, String name, String usernameEncrypted, String passwordEncrypted,
                      CredentialVisibility visibility, String createdBy, String otpOwnerUserId) {
        this.groupId = groupId;
        this.name = name;
        this.usernameEncrypted = usernameEncrypted;
        this.passwordEncrypted = passwordEncrypted;
        this.visibility = visibility;
        this.createdBy = createdBy;
        this.otpOwnerUserId = otpOwnerUserId;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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

    public String getUsernameEncrypted() {
        return usernameEncrypted;
    }

    public void setUsernameEncrypted(String usernameEncrypted) {
        this.usernameEncrypted = usernameEncrypted;
    }

    public String getPasswordEncrypted() {
        return passwordEncrypted;
    }

    public void setPasswordEncrypted(String passwordEncrypted) {
        this.passwordEncrypted = passwordEncrypted;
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
