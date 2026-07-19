package com.chandan.github_access_report.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum PermissionLevel {
    READ,
    TRIAGE,
    WRITE,
    MAINTAIN,
    ADMIN;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }
}