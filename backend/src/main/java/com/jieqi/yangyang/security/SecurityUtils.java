package com.jieqi.yangyang.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** 当前登录用户工具 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser lu) {
            return lu;
        }
        return null;
    }

    public static Long currentUserId() {
        LoginUser u = currentUser();
        return u == null ? null : u.getId();
    }

    public static boolean hasRole(String role) {
        LoginUser u = currentUser();
        return u != null && role.equalsIgnoreCase(u.getRole());
    }
}
