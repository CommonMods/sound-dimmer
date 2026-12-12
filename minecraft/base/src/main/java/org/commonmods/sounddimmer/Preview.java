package org.commonmods.sounddimmer;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

final class Preview {
    static SimpleSoundInstance create(SoundEvent event) {
        return SimpleSoundInstance.forUI(event, 1.0f, 0.35f);
    }
}
