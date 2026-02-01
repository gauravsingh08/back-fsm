package com.familysubscriptionmanager.fsm.repository;

import com.familysubscriptionmanager.fsm.model.Group;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface GroupRepository extends MongoRepository<Group, String> {

    List<Group> findByAdminId(String adminId);
}
