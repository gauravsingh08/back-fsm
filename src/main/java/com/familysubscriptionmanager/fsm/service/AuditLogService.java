package com.familysubscriptionmanager.fsm.service;

import com.familysubscriptionmanager.fsm.dto.audit.AuditLogResponse;
import com.familysubscriptionmanager.fsm.exception.ForbiddenException;
import com.familysubscriptionmanager.fsm.model.AuditEventType;
import com.familysubscriptionmanager.fsm.model.AuditLog;
import com.familysubscriptionmanager.fsm.model.GroupMember;
import com.familysubscriptionmanager.fsm.model.Role;
import com.familysubscriptionmanager.fsm.repository.AuditLogRepository;
import com.familysubscriptionmanager.fsm.repository.GroupMemberRepository;
import com.familysubscriptionmanager.fsm.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;

    public AuditLogService(AuditLogRepository auditLogRepository,
                           GroupMemberRepository groupMemberRepository,
                           UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.userRepository = userRepository;
    }

    public void log(AuditEventType eventType, String userId, String groupId, String credentialId) {
        AuditLog log = new AuditLog(eventType, userId, groupId, credentialId);
        auditLogRepository.save(log);
    }

    /** Admin-only: list audit logs for a group. */
    public List<AuditLogResponse> getByGroup(String userId, String groupId, int limit) {
        GroupMember member = groupMemberRepository.findByUserIdAndGroupId(userId, groupId)
                .orElseThrow(() -> new ForbiddenException("Not a member of this group"));
        if (member.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Admin role required to view audit logs");
        }
        List<AuditLog> logs = auditLogRepository.findByGroupIdOrderByTimestampDesc(groupId, PageRequest.of(0, limit));
        return logs.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private AuditLogResponse toResponse(AuditLog log) {
        AuditLogResponse r = new AuditLogResponse();
        r.setId(log.getId());
        r.setEventType(log.getEventType());
        r.setUserId(log.getUserId());
        userRepository.findById(log.getUserId()).ifPresent(u -> r.setUserEmail(u.getEmail()));
        r.setGroupId(log.getGroupId());
        r.setCredentialId(log.getCredentialId());
        r.setTimestamp(log.getTimestamp());
        return r;
    }
}
