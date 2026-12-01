package com.dawidbera.docvault.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DbCredentialsSecretLoaderTest {

    private final SecretsManagerClient secretsManagerClient = mock(SecretsManagerClient.class);
    private final DbCredentialsSecretLoader loader = new DbCredentialsSecretLoader(
            secretsManagerClient,
            new ObjectMapper()
    );

    @Test
    void loadsCredentialsAndBuildsJdbcUrl() {
        String payload = """
                {
                  "username": "vault_user",
                  "password": "vault_password",
                  "dbname": "docvault",
                  "host": "db.internal",
                  "port": 5433
                }
                """;
        when(secretsManagerClient.getSecretValue(any(GetSecretValueRequest.class)))
                .thenReturn(GetSecretValueResponse.builder().secretString(payload).build());

        DbCredentialsSecretLoader.DbCredentials creds = loader.load("doc-vault/db-credentials");

        assertThat(creds.username()).isEqualTo("vault_user");
        assertThat(creds.password()).isEqualTo("vault_password");
        assertThat(creds.jdbcUrl()).isEqualTo("jdbc:postgresql://db.internal:5433/docvault");
    }

    @Test
    void rejectsSecretMissingPassword() {
        when(secretsManagerClient.getSecretValue(any(GetSecretValueRequest.class)))
                .thenReturn(GetSecretValueResponse.builder().secretString("{\"username\":\"only_user\"}").build());

        assertThatThrownBy(() -> loader.load("doc-vault/db-credentials"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("password");
    }
}
