package org.commonmods.sounddimmer;

import java.util.Locale;

public record SoundEntry(String id, String name) {
    public static String displayPath(String path) {
        String label = path.replace('_', ' ').replace('.', ' ').strip();
        if (label.isEmpty()) return path;
        return Character.toUpperCase(label.charAt(0)) + label.substring(1);
    }

    public boolean matches(String query) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        return id.contains(term) || name.toLowerCase(Locale.ROOT).contains(term)
                || id.replace('_', ' ').replace('.', ' ').contains(term);
    }
}
