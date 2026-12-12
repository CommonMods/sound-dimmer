package org.commonmods.sounddimmer.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.SoundOptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.commonmods.sounddimmer.DimmerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundOptionsScreen.class)
abstract class SoundOptionsMixin extends Screen {
    protected SoundOptionsMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void soundDimmer$addButton(CallbackInfo callback) {
        for (var child : children()) {
            if (child instanceof Button done && done.getMessage().equals(CommonComponents.GUI_DONE)) {
                done.setWidth(150);
                done.setX(width / 2 + 5);
                addRenderableWidget(DimmerScreen.opener(this, width / 2 - 155, done.getY()));
                return;
            }
        }
    }
}
