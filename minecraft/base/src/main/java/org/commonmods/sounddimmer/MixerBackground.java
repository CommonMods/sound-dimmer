package org.commonmods.sounddimmer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class MixerBackground extends Screen {
    MixerBackground(Component title) {
        super(title);
    }

    @Override
    public void render(GuiGraphics graphics, int x, int y, float delta) {
        renderBackground(graphics);
        super.render(graphics, x, y, delta);
    }
}
