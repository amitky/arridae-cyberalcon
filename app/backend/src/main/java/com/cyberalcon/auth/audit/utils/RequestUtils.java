package com.cyberalcon.auth.audit.utils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Utility class to extract request-related information.
 * Used across authentication, audit, and security modules.
 */
public final class RequestUtils {

    // Prevent instantiation
    private RequestUtils() {}

    /**
     * Get the real client IP address.
     *
     * Order of resolution:
     * 1. X-Forwarded-For (Load balancer / proxy)
     * 2. X-Real-IP (Nginx / reverse proxy)
     * 3. request.getRemoteAddr() (direct client)
     *
     * @param request HttpServletRequest
     * @return client IP address
     */
    public static String getClientIp(HttpServletRequest request) {

        // Case 1: Behind load balancer or proxy
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        // Case 2: Nginx / reverse proxy
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }

        // Case 3: Direct request (local / postman / fallback)
        return request.getRemoteAddr();
    }

    /**
     * Get client device / browser information from User-Agent header.
     *
     * @param request HttpServletRequest
     * @return user-agent string or "UNKNOWN"
     */
    public static String getClientDevice(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        return (userAgent != null && !userAgent.isBlank())
                ? userAgent
                : "UNKNOWN";
    }
}
