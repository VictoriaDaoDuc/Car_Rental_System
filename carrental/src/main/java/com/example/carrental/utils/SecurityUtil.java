package com.example.carrental.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class SecurityUtil {

    public static String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return "GUEST";
        }

        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CUSTOMER"))) {
            return "CUSTOMER";
        }

        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_OWNER"))) {
            return "OWNER";
        }

        return "UNKNOWN";
    }

    public static boolean isGuest() {
        return "GUEST".equals(getCurrentUserRole());
    }
}
