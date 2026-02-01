package com.familysubscriptionmanager.fsm.repository;

import com.familysubscriptionmanager.fsm.model.Credential;
import com.familysubscriptionmanager.fsm.model.CredentialVisibility;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CredentialRepository extends MongoRepository<Credential, String> {

    List<Credential> findByGroupId(String groupId);

    List<Credential> findByGroupIdAndVisibility(String groupId, CredentialVisibility visibility);

    List<Credential> findByGroupIdAndIdIn(String groupId, List<String> credentialIds);

    void deleteByGroupId(String groupId);
}
