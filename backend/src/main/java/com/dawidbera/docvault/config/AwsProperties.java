package com.dawidbera.docvault.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Typed configuration properties for AWS and LocalStack integration.
 *
 * @param endpoint optional custom endpoint URI (used for LocalStack)
 * @param region AWS region identifier
 * @param accessKey static access key for local emulation; blank falls back to default AWS chain
 * @param secretKey static secret key for local emulation; blank falls back to default AWS chain
 * @param documentsBucket private S3 bucket name for uploaded documents
 * @param dbSecretName Secrets Manager secret name containing database credentials
 * @param presignedUrlMinutes expiration window in minutes for generated download URLs
 * @param secretsEnabled whether startup DataSource resolution loads credentials from Secrets Manager
 */
@ConfigurationProperties(prefix = "vault.aws")
public record AwsProperties(
        String endpoint,
        String region,
        String accessKey,
        String secretKey,
        String documentsBucket,
        String dbSecretName,
        long presignedUrlMinutes,
        boolean secretsEnabled
) {
}
