package com.example.books.logging;

/**
 * Simple reusable utility to mask email addresses before writing them to logs.
 * Example: krithiga@gmail.com -> k*****@gmail.com
 */
public final class EmailMasker {

    private static final String MASK = "*****";

    private EmailMasker() {
    }

    public static String mask(String email) {
        if (email == null || email.isBlank()) {
            return "***";
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        if (atIndex <= 0 || atIndex == trimmed.length() - 1) {
            return "***";
        }
        char firstChar = trimmed.charAt(0);
        String domain = trimmed.substring(atIndex);
        return firstChar + MASK + domain;
    }

    /**
     * Masks the value if it looks like an email address; otherwise returns it unchanged.
     */
    public static String maskIfEmail(String value) {
        if (value == null || !value.contains("@")) {
            return value;
        }
        return mask(value);
    }
}
