package org.commonmods.sounddimmer;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

final class Preview {
    static SimpleSoundInstance create(SoundEvent event) {
        return SimpleSoundInstance.forPreview(event, SoundSource.MASTER, 0.35f);
    }
}
