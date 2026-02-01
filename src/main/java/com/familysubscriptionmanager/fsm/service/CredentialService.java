package com.familysubscriptionmanager.fsm.service;

import com.familysubscriptionmanager.fsm.dto.credential.CredentialRequest;
import com.familysubscriptionmanager.fsm.dto.credential.CredentialResponse;
import com.familysubscriptionmanager.fsm.exception.ForbiddenException;
import com.familysubscriptionmanager.fsm.exception.ResourceNotFoundException;
import com.familysubscriptionmanager.fsm.model.*;
import com.familysubscriptionmanager.fsm.repository.*;
import com.familysubscriptionmanager.fsm.model.*;
import com.familysubscriptionmanager.fsm.repository.AccessSetRepository;
import com.familysubscriptionmanager.fsm.repository.CredentialRepository;
import com.familysubscriptionmanager.fsm.repository.GroupMemberRepository;
import com.familysubscriptionmanager.fsm.repository.UserRepository;
import com.familysubscriptionmanager.fsm.util.CredentialEncryption;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CredentialService {

    private final CredentialRepository credentialRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final AccessSetRepository accessSetRepository;
    private final UserRepository userRepository;
    private final CredentialEncryption encryption;
    private final AuditLogService auditLogService;

    public CredentialService(CredentialRepository credentialRepository,
                             GroupMemberRepository groupMemberRepository,
                             AccessSetRepository accessSetRepository,
                             UserRepository userRepository,
                             CredentialEncryption encryption,
                             AuditLogService auditLogService) {
        this.credentialRepository = credentialRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.accessSetRepository = accessSetRepository;
        this.userRepository = userRepository;
        this.encryption = encryption;
        this.auditLogService = auditLogService;
    }

    private void requireAdmin(String userId, String groupId) {
        GroupMember member = groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
        if (member.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Admin role required");
        }
    }

    /**
     * User can see credential IF: GROUP_VISIBLE OR user owns credential OR user has an AccessSet that includes this credential.
     * Admins do NOT get global visibility; they must satisfy one of these.
     */
    private boolean canSeeCredential(String userId, String groupId, Credential cred, GroupMember membership) {
        if (userId != null && userId.equals(cred.getCreatedBy())) {
            return true; // owner always sees
        }
        if (cred.getVisibility() == CredentialVisibility.GROUP_VISIBLE) {
            return true;
        }
        for (String accessSetId : membership.getAccessSetIds()) {
            AccessSet as = accessSetRepository.findById(accessSetId).orElse(null);
            if (as != null && as.getCredentialIds().contains(cred.getId())) {
                return true;
            }
        }
        return false;
    }

    /** Only the credential owner (createdBy) can update/delete or assign to access sets. */
    private void requireCredentialOwner(String userId, Credential cred) {
        if (cred.getCreatedBy() == null || !cred.getCreatedBy().equals(userId)) {
            throw new ForbiddenException("Only the credential owner can perform this action");
        }
    }

    @Transactional
    public CredentialResponse createCredential(String userId, String groupId, CredentialRequest request) {
        requireAdmin(userId, groupId);
        groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
        Credential cred = new Credential();
        cred.setGroupId(groupId);
        cred.setName(request.getName());
        cred.setUsernameEncrypted(encryption.encrypt(request.getUsername()));
        cred.setPasswordEncrypted(encryption.encrypt(request.getPassword()));
        cred.setVisibility(request.getVisibility());
        cred.setCreatedBy(userId);
        String otpOwner = (request.getOtpOwnerUserId() != null && !request.getOtpOwnerUserId().isBlank())
                ? request.getOtpOwnerUserId() : userId;
        cred.setOtpOwnerUserId(otpOwner);
        cred = credentialRepository.save(cred);
        return toResponse(cred, true, userId);
    }

    public List<CredentialResponse> getVisibleCredentials(String userId, String groupId) {
        GroupMember membership = groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
        List<Credential> all = credentialRepository.findByGroupId(groupId);
        List<Credential> visible = all.stream()
                .filter(c -> canSeeCredential(userId, groupId, c, membership))
                .toList();
        return visible.stream()
                .map(c -> toResponse(c, false, userId))
                .toList();
    }

    public CredentialResponse getCredential(String userId, String groupId, String credentialId) {
        GroupMember membership = groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
        Credential cred = credentialRepository.findById(credentialId)
                .orElseThrow(() -> new ResourceNotFoundException("Credential", credentialId));
        if (!cred.getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("Credential", credentialId);
        }
        if (!canSeeCredential(userId, groupId, cred, membership)) {
            throw new ForbiddenException("No access to this credential");
        }
        auditLogService.log(AuditEventType.CREDENTIAL_ACCESSED, userId, groupId, credentialId);
        return toResponse(cred, true, userId);
    }

    @Transactional
    public CredentialResponse updateCredential(String userId, String groupId, String credentialId, CredentialRequest request) {
        requireAdmin(userId, groupId);
        Credential cred = credentialRepository.findById(credentialId)
                .orElseThrow(() -> new ResourceNotFoundException("Credential", credentialId));
        if (!cred.getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("Credential", credentialId);
        }
        requireCredentialOwner(userId, cred);
        cred.setName(request.getName());
        cred.setUsernameEncrypted(encryption.encrypt(request.getUsername()));
        cred.setPasswordEncrypted(encryption.encrypt(request.getPassword()));
        cred.setVisibility(request.getVisibility());
        String otpOwner = (request.getOtpOwnerUserId() != null && !request.getOtpOwnerUserId().isBlank())
                ? request.getOtpOwnerUserId() : cred.getCreatedBy();
        cred.setOtpOwnerUserId(otpOwner);
        cred = credentialRepository.save(cred);
        return toResponse(cred, true, userId);
    }

    @Transactional
    public void deleteCredential(String userId, String groupId, String credentialId) {
        requireAdmin(userId, groupId);
        Credential cred = credentialRepository.findById(credentialId)
                .orElseThrow(() -> new ResourceNotFoundException("Credential", credentialId));
        if (!cred.getGroupId().equals(groupId)) {
            throw new ResourceNotFoundException("Credential", credentialId);
        }
        requireCredentialOwner(userId, cred);
        credentialRepository.delete(cred);
        for (AccessSet as : accessSetRepository.findByGroupId(groupId)) {
            as.getCredentialIds().remove(credentialId);
            accessSetRepository.save(as);
        }
    }

    private CredentialResponse toResponse(Credential c, boolean includeSecrets, String currentUserId) {
        CredentialResponse r = new CredentialResponse();
        r.setId(c.getId());
        r.setGroupId(c.getGroupId());
        r.setName(c.getName());
        r.setVisibility(c.getVisibility());
        r.setCreatedBy(c.getCreatedBy());
        userRepository.findById(c.getCreatedBy()).ifPresent(u -> r.setCreatedByEmail(u.getEmail()));
        r.setOtpOwnerUserId(c.getOtpOwnerUserId());
        userRepository.findById(c.getOtpOwnerUserId()).ifPresent(u -> r.setOtpOwnerEmail(u.getEmail()));
        if (includeSecrets) {
            r.setUsername(encryption.decrypt(c.getUsernameEncrypted()));
            r.setPassword(encryption.decrypt(c.getPasswordEncrypted()));
        } else {
            r.setUsername(mask(c.getUsernameEncrypted()));
            r.setPassword("********");
        }
        return r;
    }

    private static String mask(String s) {
        if (s == null || s.length() <= 4) return "****";
        return s.substring(0, 2) + "****" + s.substring(s.length() - 2);
    }
}
