package com.familysubscriptionmanager.fsm.controller;

import com.familysubscriptionmanager.fsm.dto.accessset.AccessSetRequest;
import com.familysubscriptionmanager.fsm.dto.accessset.AccessSetResponse;
import com.familysubscriptionmanager.fsm.dto.accessset.AssignCredentialsRequest;
import com.familysubscriptionmanager.fsm.security.AppUserDetails;
import com.familysubscriptionmanager.fsm.service.AccessSetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/access-sets")
public class AccessSetController {

    private final AccessSetService accessSetService;

    public AccessSetController(AccessSetService accessSetService) {
        this.accessSetService = accessSetService;
    }

    private String currentUserId(@AuthenticationPrincipal AppUserDetails user) {
        return user.getId();
    }

    @PostMapping
    public ResponseEntity<AccessSetResponse> create(@AuthenticationPrincipal AppUserDetails user,
                                                    @PathVariable String groupId,
                                                    @Valid @RequestBody AccessSetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accessSetService.create(currentUserId(user), groupId, request));
    }

    @GetMapping
    public ResponseEntity<List<AccessSetResponse>> list(@AuthenticationPrincipal AppUserDetails user,
                                                        @PathVariable String groupId) {
        return ResponseEntity.ok(accessSetService.listByGroup(currentUserId(user), groupId));
    }

    @GetMapping("/{accessSetId}")
    public ResponseEntity<AccessSetResponse> get(@AuthenticationPrincipal AppUserDetails user,
                                                 @PathVariable String groupId,
                                                 @PathVariable String accessSetId) {
        return ResponseEntity.ok(accessSetService.get(currentUserId(user), groupId, accessSetId));
    }

    @PutMapping("/{accessSetId}/credentials")
    public ResponseEntity<AccessSetResponse> updateCredentials(@AuthenticationPrincipal AppUserDetails user,
                                                                @PathVariable String groupId,
                                                                @PathVariable String accessSetId,
                                                                @Valid @RequestBody AssignCredentialsRequest request) {
        return ResponseEntity.ok(accessSetService.updateCredentials(currentUserId(user), groupId, accessSetId, request));
    }

    @DeleteMapping("/{accessSetId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AppUserDetails user,
                                       @PathVariable String groupId,
                                       @PathVariable String accessSetId) {
        accessSetService.delete(currentUserId(user), groupId, accessSetId);
        return ResponseEntity.noContent().build();
    }
}
