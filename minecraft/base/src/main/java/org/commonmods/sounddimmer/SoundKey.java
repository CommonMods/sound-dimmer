package org.commonmods.sounddimmer;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;

final class SoundKey {
    static ResourceLocation of(SoundInstance sound) {
        return sound.getLocation();
    }
}
