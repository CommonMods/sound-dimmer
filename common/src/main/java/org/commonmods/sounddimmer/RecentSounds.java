package org.commonmods.sounddimmer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Retain event IDs only, never live instances or references to the world. */
public final class RecentSounds {
    private static final int LIMIT = 96;
    private final Map<String, Boolean> events = new LinkedHashMap<>(LIMIT, 0.75f, true);

    public void heard(String id) {
        if (id.equals("minecraft:ui.button.click")) return;
        events.put(id, true);
        if (events.size() > LIMIT) events.remove(events.keySet().iterator().next());
    }

    public List<String> snapshot() {
        var ids = new ArrayList<>(events.keySet());
        Collections.reverse(ids);
        return List.copyOf(ids);
    }
}
