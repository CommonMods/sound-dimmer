package org.commonmods.sounddimmer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class Navigation {
    public static void open(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }
}
