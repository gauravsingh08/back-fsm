package com.familysubscriptionmanager.fsm.repository;

import com.familysubscriptionmanager.fsm.model.GroupMember;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository extends MongoRepository<GroupMember, String> {

    Optional<GroupMember> findByUserIdAndGroupId(String userId, String groupId);

    List<GroupMember> findByUserId(String userId);

    List<GroupMember> findByGroupId(String groupId);

    boolean existsByUserIdAndGroupId(String userId, String groupId);

    void deleteByGroupId(String groupId);

    void deleteByUserIdAndGroupId(String userId, String groupId);
}
