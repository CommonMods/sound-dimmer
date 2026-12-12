package org.commonmods.sounddimmer;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VolumeRulesTest {
    private static final String ID = "factory:machine.loop";

    @Test
    void limitsOnlyTheMatchingEventAndNamespace() {
        var rules = new VolumeRules(Map.of());
        rules.set(ID, 25, false);
        rules.set("factory", 50, false);
        assertEquals(0.125f, rules.gain(ID, "factory"));
        assertEquals(0.5f, rules.gain("factory:fan", "factory"));
        assertEquals(1.0f, rules.gain("other:machine.loop", "other"));
    }

    @Test
    void aTemporaryMuteCanBeUndoneWithoutWritingAnything() {
        var rules = new VolumeRules(Map.of(ID, 45));
        rules.set(ID, 0, true);
        assertEquals(0, rules.percent(ID));
        assertEquals(45, rules.saved().get(ID));
        assertTrue(rules.temporary(ID));
        rules.reset(ID, true);
        assertEquals(45, rules.percent(ID));
        assertFalse(rules.temporary(ID));
        assertFalse(rules.dirty());
    }

    @Test
    void persistentEditsSupersedeSessionValues() {
        var rules = new VolumeRules(Map.of());
        rules.set(ID, 40, true);
        rules.set(ID, 40, false);
        assertEquals(40, rules.saved().get(ID));
        assertFalse(rules.temporary(ID));
        assertTrue(rules.dirty());
        assertEquals(1, rules.revision());
        rules.reset(ID, false);
        assertTrue(rules.saved().isEmpty());
        assertEquals(2, rules.revision());
    }

    @Test
    void invalidVolumesCannotBeApplied() {
        var rules = new VolumeRules(Map.of());
        assertThrows(IllegalArgumentException.class, () -> rules.set(ID, -1, false));
        assertThrows(IllegalArgumentException.class, () -> rules.set(ID, 101, true));
        assertEquals(100, rules.percent(ID));
    }
}
