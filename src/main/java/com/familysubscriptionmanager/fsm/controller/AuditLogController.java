package com.familysubscriptionmanager.fsm.controller;

import com.familysubscriptionmanager.fsm.dto.audit.AuditLogResponse;
import com.familysubscriptionmanager.fsm.security.AppUserDetails;
import com.familysubscriptionmanager.fsm.service.AuditLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    private String currentUserId(@AuthenticationPrincipal AppUserDetails user) {
        return user.getId();
    }

    /** Admin-only: list audit logs for the group. */
    @GetMapping
    public ResponseEntity<List<AuditLogResponse>> getAuditLogs(@AuthenticationPrincipal AppUserDetails user,
                                                               @PathVariable String groupId,
                                                               @RequestParam(defaultValue = "100") int limit) {
        return ResponseEntity.ok(auditLogService.getByGroup(currentUserId(user), groupId, limit));
    }
}
