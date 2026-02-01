package com.familysubscriptionmanager.fsm.repository;

import com.familysubscriptionmanager.fsm.model.AccessSet;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AccessSetRepository extends MongoRepository<AccessSet, String> {

    List<AccessSet> findByGroupId(String groupId);

    boolean existsByGroupIdAndName(String groupId, String name);

    void deleteByGroupId(String groupId);
}
