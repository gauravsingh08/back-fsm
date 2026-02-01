package com.familysubscriptionmanager.fsm.controller;

import com.familysubscriptionmanager.fsm.dto.otp.OTPRequestResponse;
import com.familysubscriptionmanager.fsm.security.AppUserDetails;
import com.familysubscriptionmanager.fsm.service.OTPRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OTPRequestController {

    private final OTPRequestService otpRequestService;

    public OTPRequestController(OTPRequestService otpRequestService) {
        this.otpRequestService = otpRequestService;
    }

    private String currentUserId(@AuthenticationPrincipal AppUserDetails user) {
        return user.getId();
    }

    /** Member: request OTP for a credential (notifies owner; no OTP value stored). */
    @PostMapping("/groups/{groupId}/credentials/{credentialId}/request-otp")
    public ResponseEntity<OTPRequestResponse> requestOtp(@AuthenticationPrincipal AppUserDetails user,
                                                          @PathVariable String groupId,
                                                          @PathVariable String credentialId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(otpRequestService.requestOtp(currentUserId(user), groupId, credentialId));
    }

    /** Owner: mark OTP as sent. */
    @PostMapping("/otp-requests/{otpRequestId}/mark-sent")
    public ResponseEntity<OTPRequestResponse> markSent(@AuthenticationPrincipal AppUserDetails user,
                                                       @PathVariable String otpRequestId) {
        return ResponseEntity.ok(otpRequestService.markSent(currentUserId(user), otpRequestId));
    }

    /** Owner: mark OTP request as expired. */
    @PostMapping("/otp-requests/{otpRequestId}/mark-expired")
    public ResponseEntity<OTPRequestResponse> markExpired(@AuthenticationPrincipal AppUserDetails user,
                                                          @PathVariable String otpRequestId) {
        return ResponseEntity.ok(otpRequestService.markExpired(currentUserId(user), otpRequestId));
    }

    /** Owner: list pending OTP requests. */
    @GetMapping("/otp-requests/pending")
    public ResponseEntity<List<OTPRequestResponse>> getPending(@AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(otpRequestService.getPendingForOwner(currentUserId(user)));
    }

    /** Owner: list all OTP requests. */
    @GetMapping("/otp-requests")
    public ResponseEntity<List<OTPRequestResponse>> getAllForOwner(@AuthenticationPrincipal AppUserDetails user,
                                                                  @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(otpRequestService.getAllForOwner(currentUserId(user), limit));
    }

    /** Current user: list OTP requests they made. */
    @GetMapping("/my-otp-requests")
    public ResponseEntity<List<OTPRequestResponse>> getMyRequests(@AuthenticationPrincipal AppUserDetails user,
                                                                  @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(otpRequestService.getRequestsByUser(currentUserId(user), limit));
    }
}
