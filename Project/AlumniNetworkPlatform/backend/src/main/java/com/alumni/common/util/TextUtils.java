package com.alumni.common.util;

import java.util.Locale;

/**
 * Common string normalization helpers shared across service classes.
 */
public final class TextUtils {

    private TextUtils() {
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
