package org.commonmods.sounddimmer.mixin;

import java.util.Map;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.commonmods.sounddimmer.Dimmer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;
    @Shadow protected abstract float calculateVolume(SoundInstance sound);
    @Unique private long soundDimmer$lastRevision;

    // play() stores raw volume, attenuation range, then the final channel volume.
    // Leave the first two untouched so distance and subtitle notifications stay vanilla.
    @ModifyVariable(method = "play", at = @At("STORE"), ordinal = 2, allow = 1)
    private float soundDimmer$onPlay(float volume, SoundInstance sound) {
        return Dimmer.volume(sound, volume, true);
    }

    @Inject(method = "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F",
            at = @At("RETURN"), cancellable = true)
    private void soundDimmer$onVolumeUpdate(SoundInstance sound, CallbackInfoReturnable<Float> result) {
        float original = result.getReturnValueF();
        float adjusted = Dimmer.volume(sound, original, false);
        if (adjusted != original) result.setReturnValue(adjusted);
    }

    // Non-ticking loops would otherwise keep their old gain until the next category change.
    @Inject(method = "tick", at = @At("HEAD"))
    private void soundDimmer$refreshPlayingSounds(CallbackInfo callback) {
        long revision = Dimmer.revision();
        if (revision == soundDimmer$lastRevision) return;
        soundDimmer$lastRevision = revision;
        instanceToChannel.forEach((sound, handle) -> {
            float volume = calculateVolume(sound);
            handle.execute(channel -> channel.setVolume(volume));
        });
    }
}
