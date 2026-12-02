package com.moonclient.fastclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class FastClientMod implements ClientModInitializer {
    /** Written by the launcher before each launch; see FastClientModInstaller. */
    private static final String CONFIG_FILE = "fastclient.properties";

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(new ArmorHud()::render);
        BlockOverlay.setEnabled(readBlockOverlayFlag());
        WorldRenderEvents.LAST.register(BlockOverlay::render);
    }

    private static boolean readBlockOverlayFlag() {
        Path path = FabricLoader.getInstance().getGameDir().resolve(CONFIG_FILE);
        if (!Files.exists(path)) {
            return false;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
        } catch (Exception ignored) {
            return false;
        }
        return Boolean.parseBoolean(props.getProperty("block_overlay", "false"));
    }
}
