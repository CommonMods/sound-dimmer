package org.commonmods.sounddimmer;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;

final class SoundKey {
    static Identifier of(SoundInstance sound) {
        return sound.getIdentifier();
    }
}
