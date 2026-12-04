package com.example.vms.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
@ConditionalOnProperty(
        prefix = "app.storage",
        name = "provider",
        havingValue = "s3"
)
public class S3Config {

    /**
     * Creates and configures an AWS S3 client using the configured AWS region
     * and the default AWS credentials provider chain.
     *
     * @param properties the S3 storage configuration properties containing
     *                   the AWS region
     * @return a configured {@link S3Client} instance
     * @throws IllegalStateException if the AWS region is not configured
     */
    @Bean(destroyMethod = "close")
    public S3Client s3Client(S3StorageProperties properties) {

        if (properties.getRegion() == null
                || properties.getRegion().isBlank()) {
            throw new IllegalStateException(
                    "AWS S3 region must be configured."
            );
        }

        return S3Client.builder()
                .region(Region.of(properties.getRegion()))
                .credentialsProvider(
                        DefaultCredentialsProvider.create()
                )
                .build();
    }
}