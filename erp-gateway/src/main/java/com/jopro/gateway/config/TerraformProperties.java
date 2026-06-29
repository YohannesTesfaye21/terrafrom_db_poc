package com.jopro.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "terraform")
public record TerraformProperties(
        String rootDir,
        String envDir,
        String tenantsJson,
        String awsEndpointUrl,
        String awsRegion,
        String awsAccessKeyId,
        String awsSecretAccessKey
) {
}
