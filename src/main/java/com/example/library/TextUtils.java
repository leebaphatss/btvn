package com.example.library;

import java.text.Normalizer;

public final class TextUtils {
    private TextUtils() {
    }

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String lower = input.toLowerCase();
        String normalized = Normalizer.normalize(lower, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}
