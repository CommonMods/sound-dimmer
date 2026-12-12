package org.commonmods.sounddimmer.mixin;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.commonmods.sounddimmer.Dimmer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SoundEngine.class)
abstract class PlayVolumeMixin {
    // NeoForge moves the volume calculation into playWithoutEvent after firing its sound event.
    @ModifyVariable(method = {"play", "playWithoutEvent"},
            at = @At("STORE"), ordinal = 2, require = 1, allow = 1)
    private float soundDimmer$onPlay(float volume, SoundInstance sound) {
        return Dimmer.volume(sound, volume, true);
    }
}
