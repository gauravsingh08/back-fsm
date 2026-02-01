package com.familysubscriptionmanager.fsm.repository;

import com.familysubscriptionmanager.fsm.model.GroupInvite;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface GroupInviteRepository extends MongoRepository<GroupInvite, String> {

    List<GroupInvite> findByGroupId(String groupId);

    List<GroupInvite> findByEmail(String email);

    Optional<GroupInvite> findByGroupIdAndEmail(String groupId, String email);

    boolean existsByGroupIdAndEmail(String groupId, String email);

    void deleteByGroupId(String groupId);
}
