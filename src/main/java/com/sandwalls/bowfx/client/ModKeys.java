package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ModKeys
{
    private ModKeys() {}

    public static final String CATEGORY = "key.categories.bowfx"; // nothing could be better, when I'm with you

    public static final KeyMapping OPEN_PANEL = new KeyMapping(
            "key.bowfx.panel",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_GRAVE_ACCENT,
            CATEGORY);
}
