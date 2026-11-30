package com.moonclient.fastclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

/** Draws the worn armor pieces with their durability in the bottom-left corner. */
public class ArmorHud {
    private static final int ITEM_SIZE = 16;
    private static final int SPACING = 4;

    public void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        PlayerEntity player = client.player;
        int x = 4;
        int baseY = client.getWindow().getScaledHeight() - ITEM_SIZE - 40;
        // Armor list is ordered boots, leggings, chestplate, helmet; draw helmet at the top.
        for (int i = 3; i >= 0; i--) {
            ItemStack stack = player.getInventory().armor.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            int y = baseY + (3 - i) * (ITEM_SIZE + SPACING);
            context.drawItem(stack, x, y);
            if (stack.isDamageable()) {
                int remaining = stack.getMaxDamage() - stack.getDamage();
                context.drawText(client.textRenderer, String.valueOf(remaining),
                        x + ITEM_SIZE + 4, y + 4, 0xFFFFFF, true);
            }
        }
    }
}
