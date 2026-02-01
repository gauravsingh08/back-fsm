package com.familysubscriptionmanager.fsm.repository;

import com.familysubscriptionmanager.fsm.model.AuditLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {

    List<AuditLog> findByGroupIdOrderByTimestampDesc(String groupId, Pageable pageable);
}
