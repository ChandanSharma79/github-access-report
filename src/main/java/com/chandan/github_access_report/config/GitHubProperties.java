package com.chandan.github_access_report.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

    @Validated
    @ConfigurationProperties(prefix = "github")
    public record GitHubProperties(

            @NotBlank(message = "github.token must be set - export GITHUB_TOKEN or set github.token in application.properties")
            String token,

            @NotBlank(message = "github.organization must be set - export GITHUB_ORGANIZATION or set github.organization in application.properties")
            String organization,

            @NotBlank(message = "github.base-url must not be blank")
            String baseUrl,

            @Min(value = 1, message = "github.per-page must be at least 1")
            int perPage,

            @Min(value = 1, message = "github.max-concurrent-requests must be at least 1")
            int maxConcurrentRequests
    ) {
    }

