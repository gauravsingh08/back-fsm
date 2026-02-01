package com.familysubscriptionmanager.fsm.config;

import com.familysubscriptionmanager.fsm.util.CredentialEncryption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EncryptionConfig {

    @Bean
    public CredentialEncryption credentialEncryption(@Value("${fsm.encryption.key}") String key) {
        return new CredentialEncryption(key);
    }
}
