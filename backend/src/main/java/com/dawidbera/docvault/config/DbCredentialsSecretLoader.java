package com.dawidbera.docvault.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

/**
 * Loads PostgreSQL connection credentials from AWS Secrets Manager.
 * Fails fast when expected JSON keys are missing or empty.
 */
@Component
public class DbCredentialsSecretLoader {

    private final SecretsManagerClient secretsManagerClient;
    private final ObjectMapper objectMapper;

    public DbCredentialsSecretLoader(SecretsManagerClient secretsManagerClient, ObjectMapper objectMapper) {
        this.secretsManagerClient = secretsManagerClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Fetches and parses database credentials from the specified secret name or ARN.
     *
     * @param secretId secret identifier in AWS Secrets Manager
     * @return parsed database connection credentials
     */
    public DbCredentials load(String secretId) {
        GetSecretValueResponse response = secretsManagerClient.getSecretValue(
                GetSecretValueRequest.builder().secretId(secretId).build()
        );
        String secretString = response.secretString();
        if (secretString == null || secretString.isBlank()) {
            throw new IllegalStateException("Secret '" + secretId + "' returned an empty secretString.");
        }

        try {
            JsonNode root = objectMapper.readTree(secretString);
            String username = requireText(root, "username", secretId);
            String password = requireText(root, "password", secretId);
            String dbname = optionalText(root, "dbname", "docvault");
            String host = optionalText(root, "host", "localhost");
            int port = root.hasNonNull("port") ? root.get("port").asInt(5432) : 5432;
            return new DbCredentials(username, password, dbname, host, port);
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse JSON credentials from secret '" + secretId + "'.", ex);
        }
    }

    private static String requireText(JsonNode root, String field, String secretId) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull() || node.asText().isBlank()) {
            throw new IllegalStateException("Secret '" + secretId + "' is missing required field '" + field + "'.");
        }
        return node.asText();
    }

    private static String optionalText(JsonNode root, String field, String fallback) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull() || node.asText().isBlank()) {
            return fallback;
        }
        return node.asText();
    }

    /**
     * Structured PostgreSQL credentials retrieved from Secrets Manager.
     */
    public record DbCredentials(String username, String password, String dbname, String host, int port) {
        public String jdbcUrl() {
            return "jdbc:postgresql://" + host + ":" + port + "/" + dbname;
        }
    }
}
