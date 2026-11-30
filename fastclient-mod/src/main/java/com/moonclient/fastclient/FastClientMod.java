package com.moonclient.fastclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class FastClientMod implements ClientModInitializer {
    private static final String CATEGORY = "key.categories.moon_fastclient";
    private static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.moon_fastclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> ZoomState.setZooming(zoomKey.isPressed()));
        HudRenderCallback.EVENT.register(new ArmorHud()::render);
    }
}
