package org.commonmods.sounddimmer;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// From 1.21.1 the default screen renders its own background.
abstract class MixerBackground extends Screen {
    MixerBackground(Component title) {
        super(title);
    }
}
