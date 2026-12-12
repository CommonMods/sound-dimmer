package org.commonmods.sounddimmer;

import java.util.HashMap;
import java.util.Map;

/** A session override always wins over its saved counterpart. */
public final class VolumeRules {
    private final Map<String, Integer> saved;
    private final Map<String, Integer> session = new HashMap<>();
    private long revision;
    private boolean dirty;

    public VolumeRules(Map<String, Integer> settings) {
        saved = new HashMap<>(settings);
    }

    public int percent(String key) {
        Integer temporary = session.get(key);
        return temporary != null ? temporary : saved.getOrDefault(key, 100);
    }

    public float gain(String id, String namespace) {
        if (saved.isEmpty() && session.isEmpty()) return 1.0f;
        return (percent(id) * percent(namespace)) / 10000.0f;
    }

    public long revision() {
        return revision;
    }

    public boolean temporary(String key) {
        return session.containsKey(key);
    }

    public void set(String key, int value, boolean temporary) {
        if (value < 0 || value > 100) throw new IllegalArgumentException("Volume outside 0–100");
        int previous = percent(key);
        if (temporary) {
            if (value == saved.getOrDefault(key, 100)) session.remove(key);
            else session.put(key, value);
        } else {
            session.remove(key);
            if (value != saved.getOrDefault(key, 100)) {
                if (value == 100) saved.remove(key);
                else saved.put(key, value);
                dirty = true;
            }
        }
        if (previous != value) revision++;
    }

    public void reset(String key, boolean temporary) {
        set(key, temporary ? saved.getOrDefault(key, 100) : 100, temporary);
    }

    public Map<String, Integer> saved() {
        return Map.copyOf(saved);
    }

    public boolean dirty() {
        return dirty;
    }

    public void markSaved() {
        dirty = false;
    }
}
