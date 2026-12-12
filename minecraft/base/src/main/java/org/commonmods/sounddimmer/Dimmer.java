package org.commonmods.sounddimmer;

import java.io.IOException;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;

public final class Dimmer {
    private static final System.Logger LOG = System.getLogger("Sound Dimmer");
    private static final VolumeFile FILE = new VolumeFile(Minecraft.getInstance().gameDirectory.toPath()
            .resolve("config/sound-dimmer.cfg"));
    static boolean sessionOnly;
    static final VolumeRules RULES = load();
    static final RecentSounds RECENT = new RecentSounds();
    static SoundInstance preview;

    private Dimmer() {}

    private static VolumeRules load() {
        try {
            return FILE.read();
        } catch (IOException e) {
            // Never replace a user's unreadable config with default settings.
            sessionOnly = true;
            LOG.log(System.Logger.Level.WARNING, "Cannot read sound-dimmer.cfg. Using temporary settings.", e);
            return new VolumeRules(Map.of());
        }
    }

    static boolean save() {
        try {
            if (!sessionOnly) FILE.write(RULES);
            return true;
        } catch (IOException e) {
            LOG.log(System.Logger.Level.WARNING, "Cannot save sound-dimmer.cfg.", e);
            return false;
        }
    }

    public static long revision() {
        return RULES.revision();
    }

    public static float volume(SoundInstance sound, float volume, boolean starting) {
        if (sound == preview) return volume;
        var id = SoundKey.of(sound);
        String name = id.toString();
        if (starting && volume > 0) RECENT.heard(name);
        return volume * RULES.gain(name, id.getNamespace());
    }
}
