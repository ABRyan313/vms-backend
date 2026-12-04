package com.example.vms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Holds the AWS S3 storage configuration properties.
 *
 * <p>These properties are bound from the application configuration
 * using the {@code app.storage.s3} prefix. They define the S3 bucket
 * and AWS region used by the application's S3 storage implementation.</p>
 */
@ConfigurationProperties(prefix = "app.storage.s3")
public class S3StorageProperties {

    private String bucket;
    private String region;

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }
}
