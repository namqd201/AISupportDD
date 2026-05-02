package com.tmdt.aisupportdd.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    private SecurityUtils() {}

    /**
     * Lấy userId từ JWT token (đã được JwtAuthenticationFilter set vào request attribute).
     * Nếu không có token (anonymous), trả về null.
     */
    public static Long getCurrentUserId(HttpServletRequest request) {
        if (request == null) return null;
        Object userId = request.getAttribute("currentUserId");
        if (userId instanceof Long l) return l;
        if (userId instanceof Number n) return n.longValue();
        return null;
    }

    /**
     * Kiểm tra user hiện tại có đang authenticated không.
     */
    public static boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal());
    }
}
