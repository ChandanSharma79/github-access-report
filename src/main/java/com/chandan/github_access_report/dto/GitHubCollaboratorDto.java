package com.chandan.github_access_report.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubCollaboratorDto(
        long id,
        String login,
        GitHubPermissionsDto permissions,
        @JsonProperty("role_name") String roleName
) {
}