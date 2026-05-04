package com.qa.utils;

import java.time.Instant;
import java.util.Locale;

public final class TestUtils {

    private TestUtils() {
        // Utility class
    }

    public static String generateUsername(String prefix) {
        String sanitizedPrefix = prefix == null || prefix.isBlank() ? "user" : prefix.trim();
        return sanitizedPrefix.toLowerCase(Locale.ROOT) + "_" + Instant.now().toEpochMilli();
    }

    public static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    public static String buildUserJson(String username,
                                       String password,
                                       String name,
                                       String jobTitle,
                                       int age,
                                       String description,
                                       double balance,
                                       boolean admin,
                                       boolean userLocked) {
        return String.format(
                "{\"username\":\"%s\",\"password\":\"%s\",\"name\":\"%s\",\"jobtitle\":\"%s\",\"age\":%d,\"description\":\"%s\",\"balance\":%.2f,\"admin\":%s,\"user_locked\":%s}",
                escapeJson(username),
                escapeJson(password),
                escapeJson(name),
                escapeJson(jobTitle),
                age,
                escapeJson(description),
                balance,
                Boolean.toString(admin),
                Boolean.toString(userLocked));
    }
}
