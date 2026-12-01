package com.dawidbera.docvault.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Builds the primary PostgreSQL DataSource using credentials fetched from AWS Secrets Manager.
 * Disabled in test profiles where an embedded database is configured explicitly.
 */
@Configuration
@ConditionalOnProperty(name = "vault.aws.secrets-enabled", havingValue = "true", matchIfMissing = true)
public class SecretDataSourceConfig {

    @Bean
    public DataSource dataSource(AwsProperties awsProperties, DbCredentialsSecretLoader secretLoader) {
        DbCredentialsSecretLoader.DbCredentials creds = secretLoader.load(awsProperties.dbSecretName());
        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .driverClassName("org.postgresql.Driver")
                .url(creds.jdbcUrl())
                .username(creds.username())
                .password(creds.password())
                .build();
    }
}
