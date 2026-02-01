package com.familysubscriptionmanager.fsm.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "otp_requests")
public class OTPRequest {

    @Id
    private String id;
    @Indexed
    private String credentialId;
    private String requestedBy;
    private String ownerId;
    private OTPRequestStatus status;
    private Instant createdAt;

    public OTPRequest() {
    }

    public OTPRequest(String credentialId, String requestedBy, String ownerId) {
        this.credentialId = credentialId;
        this.requestedBy = requestedBy;
        this.ownerId = ownerId;
        this.status = OTPRequestStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCredentialId() {
        return credentialId;
    }

    public void setCredentialId(String credentialId) {
        this.credentialId = credentialId;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public OTPRequestStatus getStatus() {
        return status;
    }

    public void setStatus(OTPRequestStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
