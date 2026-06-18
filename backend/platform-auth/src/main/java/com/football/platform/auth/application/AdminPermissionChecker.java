package com.football.platform.auth.application;

public interface AdminPermissionChecker {

    boolean hasAccess(Long userId, String path);
}
