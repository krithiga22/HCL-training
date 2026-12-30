package com.example.studentmanagement.logging;

import java.util.regex.Pattern;

/**
 * Utility to sanitize personal information and credentials before writing to logs.
 * Prevents passwords, tokens, and raw email addresses from leaking into diagnostic logs.
 */
public final class LogSanitizer {

    private static final String EMAIL_MASK = "*****";
    private static final Pattern SECRET_PAIR_PATTERN = Pattern.compile(
            "(?i)(password|passwd|pwd|token|access_token|refresh_token|secret|authorization)\\s*[:=]\\s*[^\\s,;]+");

    private LogSanitizer() {
    }

    /**
     * Masks an email address: "ananya.sharma@example.com" -> "a*****@example.com".
     */
    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "***";
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        if (atIndex <= 0 || atIndex == trimmed.length() - 1) {
            return "***";
        }
        return trimmed.charAt(0) + EMAIL_MASK + trimmed.substring(atIndex);
    }

    /**
     * Redacts key=value or key:value pairs for passwords, tokens, secrets, and Authorization headers.
     */
    public static String redactSecrets(String input) {
        if (input == null || input.isBlank()) {
            return input;
        }
        return SECRET_PAIR_PATTERN.matcher(input).replaceAll("$1=[REDACTED]");
    }
}
