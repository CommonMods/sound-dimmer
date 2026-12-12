package org.commonmods.sounddimmer;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecentSoundsTest {
    @Test
    void repeatsComeFirstWithoutMovingAnOpenList() {
        var history = new RecentSounds();
        history.heard("a:1");
        history.heard("b:2");
        var snapshot = history.snapshot();
        history.heard("a:1");
        history.heard("minecraft:ui.button.click");
        assertEquals(List.of("b:2", "a:1"), snapshot);
        assertEquals(List.of("a:1", "b:2"), history.snapshot());
    }

    @Test
    void olderEventsAreEvicted() {
        var history = new RecentSounds();
        for (int i = 0; i < 250; i++) history.heard("mod:event." + i);
        assertEquals(96, history.snapshot().size());
        assertFalse(history.snapshot().contains("mod:event.0"));
        assertEquals("mod:event.249", history.snapshot().get(0));
    }

    @Test
    void eventsWithoutSubtitlesHaveReadableNames() {
        assertEquals("Block portal travel", SoundEntry.displayPath("block.portal.travel"));
        assertEquals("Machine loud loop", SoundEntry.displayPath("machine.loud_loop"));
    }

    @Test
    void matchesLocalizedSubtitlesNamespaceAndReadablePath() {
        var entry = new SoundEntry("example:block.solar_panel", "太陽光パネル");
        assertTrue(entry.matches(" 太陽 "));
        assertTrue(entry.matches("Solar panel"));
        assertTrue(entry.matches("EXAMPLE"));
        assertFalse(entry.matches("minecraft"));
    }
}
