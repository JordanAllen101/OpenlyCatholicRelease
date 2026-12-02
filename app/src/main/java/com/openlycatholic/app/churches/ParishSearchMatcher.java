package com.openlycatholic.app.churches;

import java.util.Locale;

final class ParishSearchMatcher {

    private ParishSearchMatcher() {
    }

    static boolean matches(String query, String... values) {
        String normalizedQuery = normalize(query);
        if (normalizedQuery.isEmpty()) {
            return true;
        }

        StringBuilder searchable = new StringBuilder();
        for (String value : values) {
            String normalizedValue = normalize(value);
            if (!normalizedValue.isEmpty()) {
                if (searchable.length() > 0) {
                    searchable.append(' ');
                }
                searchable.append(normalizedValue);
            }
        }
        return searchable.toString().contains(normalizedQuery);
    }

    private static String normalize(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "";
        }

        String[] words = value.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .trim()
                .split("\\s+");
        StringBuilder normalized = new StringBuilder();
        for (String word : words) {
            if (normalized.length() > 0) {
                normalized.append(' ');
            }
            normalized.append("st".equals(word) ? "saint" : word);
        }
        return normalized.toString();
    }
}
