package org.commonmods.sounddimmer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class VolumeFileTest {
    @TempDir Path dir;

    @Test
    void roundTripExcludesTemporaryChanges() throws IOException {
        Path path = dir.resolve("config/sound-dimmer.cfg");
        var file = new VolumeFile(path);
        var rules = file.read();
        rules.set("minecraft:block.portal.ambient", 15, true);
        file.write(rules);
        assertFalse(Files.exists(path));
        rules.set("machine", 60, false);
        rules.set("machine:engine.running", 20, false);
        rules.set("machine:engine.running", 0, true);
        file.write(rules);
        assertFalse(rules.dirty());
        var reloaded = file.read();
        assertEquals(60, reloaded.percent("machine"));
        assertEquals(20, reloaded.percent("machine:engine.running"));
        assertEquals(100, reloaded.percent("minecraft:block.portal.ambient"));
        reloaded.reset("machine", false);
        file.write(reloaded);
        assertEquals(100, file.read().percent("machine"));
    }

    @Test
    void malformedFilesAreNeverRewritten() throws IOException {
        Path path = dir.resolve("sound-dimmer.cfg");
        var file = new VolumeFile(path);
        for (String line : new String[]{"missing separator", "bad key=90", "beep=110", "beep=a"}) {
            Files.writeString(path, line);
            assertThrows(IOException.class, file::read);
            assertEquals(line, Files.readString(path));
        }
    }

    @Test
    void aFailedSaveLeavesSettingsDirtyForRecovery() throws IOException {
        Path path = dir.resolve("config");
        var file = new VolumeFile(path.resolve("sound-dimmer.cfg"));
        var rules = file.read();
        rules.set("machine", 25, false);
        Files.writeString(path, "occupied");
        assertThrows(IOException.class, () -> file.write(rules));
        assertTrue(rules.dirty());
        assertEquals("occupied", Files.readString(path));
    }
}
