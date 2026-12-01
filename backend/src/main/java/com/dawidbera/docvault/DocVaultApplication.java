package com.dawidbera.docvault;

import com.dawidbera.docvault.config.AwsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point for the Cloud-Native Document Vault backend service.
 */
@SpringBootApplication
@EnableConfigurationProperties(AwsProperties.class)
public class DocVaultApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocVaultApplication.class, args);
    }
}
