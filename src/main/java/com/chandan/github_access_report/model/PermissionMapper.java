package com.chandan.github_access_report.model;

import com.chandan.github_access_report.dto.GitHubPermissionsDto;

public final class PermissionMapper {

    private PermissionMapper() {
    }

    public static PermissionLevel toPermissionLevel(GitHubPermissionsDto permissions) {
        if (permissions == null) {
            return PermissionLevel.READ;
        }
        if (permissions.admin()) {
            return PermissionLevel.ADMIN;
        }
        if (permissions.maintain()) {
            return PermissionLevel.MAINTAIN;
        }
        if (permissions.push()) {
            return PermissionLevel.WRITE;
        }
        if (permissions.triage()) {
            return PermissionLevel.TRIAGE;
        }
        return PermissionLevel.READ;
    }
}