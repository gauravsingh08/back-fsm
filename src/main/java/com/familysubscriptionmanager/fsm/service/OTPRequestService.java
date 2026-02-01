package com.familysubscriptionmanager.fsm.service;

import com.familysubscriptionmanager.fsm.dto.otp.OTPRequestResponse;
import com.familysubscriptionmanager.fsm.exception.BadRequestException;
import com.familysubscriptionmanager.fsm.exception.ForbiddenException;
import com.familysubscriptionmanager.fsm.exception.ResourceNotFoundException;
import com.familysubscriptionmanager.fsm.model.*;
import com.familysubscriptionmanager.fsm.repository.*;
import com.familysubscriptionmanager.fsm.model.AuditEventType;
import com.familysubscriptionmanager.fsm.model.Credential;
import com.familysubscriptionmanager.fsm.model.OTPRequest;
import com.familysubscriptionmanager.fsm.model.OTPRequestStatus;
import com.familysubscriptionmanager.fsm.repository.CredentialRepository;
import com.familysubscriptionmanager.fsm.repository.GroupMemberRepository;
import com.familysubscriptionmanager.fsm.repository.OTPRequestRepository;
import com.familysubscriptionmanager.fsm.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OTPRequestService {

    private final OTPRequestRepository otpRequestRepository;
    private final CredentialRepository credentialRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public OTPRequestService(OTPRequestRepository otpRequestRepository,
                             CredentialRepository credentialRepository,
                             GroupMemberRepository groupMemberRepository,
                             UserRepository userRepository,
                             AuditLogService auditLogService) {
        this.otpRequestRepository = otpRequestRepository;
        this.credentialRepository = credentialRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * Member requests OTP → backend notifies owner (we only create OTPRequest record; no OTP value stored).
     */
    @Transactional
    public OTPRequestResponse requestOtp(String userId, String groupId, String credentialId) {
        groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
        Credential cred = credentialRepository.findById(credentialId)
                .orElseThrow(() -> new ResourceNotFoundException("Credential", credentialId));
        if (!cred.getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("Credential", credentialId);
        }
        String ownerId = cred.getOtpOwnerUserId();
        if (ownerId == null || ownerId.isBlank()) {
            throw new BadRequestException("Credential has no OTP owner");
        }
        OTPRequest req = new OTPRequest(credentialId, userId, ownerId);
        req = otpRequestRepository.save(req);
        auditLogService.log(AuditEventType.OTP_REQUESTED, userId, groupId, credentialId);
        return toResponse(req, cred.getName());
    }

    /**
     * Owner marks OTP as sent (manual flow; no OTP value stored).
     */
    @Transactional
    public OTPRequestResponse markSent(String userId, String otpRequestId) {
        OTPRequest req = otpRequestRepository.findById(otpRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("OTPRequest", otpRequestId));
        if (!req.getOwnerId().equals(userId)) {
            throw new ForbiddenException("Only the OTP owner can mark as sent");
        }
        if (req.getStatus() != OTPRequestStatus.PENDING) {
            throw new BadRequestException("Request is not pending");
        }
        req.setStatus(OTPRequestStatus.SENT);
        req = otpRequestRepository.save(req);
        Credential cred = credentialRepository.findById(req.getCredentialId()).orElse(null);
        auditLogService.log(AuditEventType.OTP_SENT, userId, cred != null ? cred.getGroupId() : null, req.getCredentialId());
        return toResponse(req, cred != null ? cred.getName() : null);
    }

    @Transactional
    public OTPRequestResponse markExpired(String userId, String otpRequestId) {
        OTPRequest req = otpRequestRepository.findById(otpRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("OTPRequest", otpRequestId));
        if (!req.getOwnerId().equals(userId)) {
            throw new ForbiddenException("Only the OTP owner can mark as expired");
        }
        req.setStatus(OTPRequestStatus.EXPIRED);
        req = otpRequestRepository.save(req);
        Credential cred = credentialRepository.findById(req.getCredentialId()).orElse(null);
        return toResponse(req, cred != null ? cred.getName() : null);
    }

    /** Pending requests for the current user (as owner). */
    public List<OTPRequestResponse> getPendingForOwner(String userId) {
        List<OTPRequest> list = otpRequestRepository.findByOwnerIdAndStatus(userId, OTPRequestStatus.PENDING);
        return list.stream().map(r -> {
            Credential c = credentialRepository.findById(r.getCredentialId()).orElse(null);
            return toResponse(r, c != null ? c.getName() : null);
        }).toList();
    }

    /** All OTP requests for owner (for owner view). */
    public List<OTPRequestResponse> getAllForOwner(String userId, int limit) {
        List<OTPRequest> list = otpRequestRepository.findByOwnerIdOrderByCreatedAtDesc(userId,
                PageRequest.of(0, limit));
        return list.stream().map(r -> {
            Credential c = credentialRepository.findById(r.getCredentialId()).orElse(null);
            return toResponse(r, c != null ? c.getName() : null);
        }).toList();
    }

    /** Requests made by the current user. */
    public List<OTPRequestResponse> getRequestsByUser(String userId, int limit) {
        List<OTPRequest> list = otpRequestRepository.findByRequestedByOrderByCreatedAtDesc(userId,
                PageRequest.of(0, limit));
        return list.stream().map(r -> {
            Credential c = credentialRepository.findById(r.getCredentialId()).orElse(null);
            return toResponse(r, c != null ? c.getName() : null);
        }).toList();
    }

    private OTPRequestResponse toResponse(OTPRequest r, String credentialName) {
        OTPRequestResponse res = new OTPRequestResponse();
        res.setId(r.getId());
        res.setCredentialId(r.getCredentialId());
        res.setCredentialName(credentialName);
        res.setRequestedBy(r.getRequestedBy());
        userRepository.findById(r.getRequestedBy()).ifPresent(u -> res.setRequestedByEmail(u.getEmail()));
        res.setOwnerId(r.getOwnerId());
        res.setStatus(r.getStatus());
        res.setCreatedAt(r.getCreatedAt());
        return res;
    }
}
