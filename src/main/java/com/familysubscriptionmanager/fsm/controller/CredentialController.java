package com.familysubscriptionmanager.fsm.controller;

import com.familysubscriptionmanager.fsm.dto.credential.CredentialRequest;
import com.familysubscriptionmanager.fsm.dto.credential.CredentialResponse;
import com.familysubscriptionmanager.fsm.security.AppUserDetails;
import com.familysubscriptionmanager.fsm.service.CredentialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/credentials")
public class CredentialController {

    private final CredentialService credentialService;

    public CredentialController(CredentialService credentialService) {
        this.credentialService = credentialService;
    }

    private String currentUserId(@AuthenticationPrincipal AppUserDetails user) {
        return user.getId();
    }

    @PostMapping
    public ResponseEntity<CredentialResponse> createCredential(@AuthenticationPrincipal AppUserDetails user,
                                                               @PathVariable String groupId,
                                                               @Valid @RequestBody CredentialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(credentialService.createCredential(currentUserId(user), groupId, request));
    }

    @GetMapping
    public ResponseEntity<List<CredentialResponse>> getCredentials(@AuthenticationPrincipal AppUserDetails user,
                                                                   @PathVariable String groupId) {
        return ResponseEntity.ok(credentialService.getVisibleCredentials(currentUserId(user), groupId));
    }

    @GetMapping("/{credentialId}")
    public ResponseEntity<CredentialResponse> getCredential(@AuthenticationPrincipal AppUserDetails user,
                                                            @PathVariable String groupId,
                                                            @PathVariable String credentialId) {
        return ResponseEntity.ok(credentialService.getCredential(currentUserId(user), groupId, credentialId));
    }

    @PutMapping("/{credentialId}")
    public ResponseEntity<CredentialResponse> updateCredential(@AuthenticationPrincipal AppUserDetails user,
                                                               @PathVariable String groupId,
                                                               @PathVariable String credentialId,
                                                               @Valid @RequestBody CredentialRequest request) {
        return ResponseEntity.ok(credentialService.updateCredential(currentUserId(user), groupId, credentialId, request));
    }

    @DeleteMapping("/{credentialId}")
    public ResponseEntity<Void> deleteCredential(@AuthenticationPrincipal AppUserDetails user,
                                                  @PathVariable String groupId,
                                                  @PathVariable String credentialId) {
        credentialService.deleteCredential(currentUserId(user), groupId, credentialId);
        return ResponseEntity.noContent().build();
    }
}
