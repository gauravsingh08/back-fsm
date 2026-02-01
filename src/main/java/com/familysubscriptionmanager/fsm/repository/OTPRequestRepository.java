package com.familysubscriptionmanager.fsm.repository;

import com.familysubscriptionmanager.fsm.model.OTPRequest;
import com.familysubscriptionmanager.fsm.model.OTPRequestStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OTPRequestRepository extends MongoRepository<OTPRequest, String> {

    List<OTPRequest> findByOwnerIdAndStatus(String ownerId, OTPRequestStatus status);

    List<OTPRequest> findByOwnerIdOrderByCreatedAtDesc(String ownerId, Pageable pageable);

    List<OTPRequest> findByCredentialIdOrderByCreatedAtDesc(String credentialId, Pageable pageable);

    List<OTPRequest> findByRequestedByOrderByCreatedAtDesc(String requestedBy, Pageable pageable);
}
