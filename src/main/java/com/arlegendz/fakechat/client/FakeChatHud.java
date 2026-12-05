package com.arlegendz.fakechat.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public class FakeChatHud {
    private static final int SCALE = 2;
    private static final int MARGIN = 4;
    private static final int Y_OFFSET = 18; // below StunSlam-style icon at top-right

    private static final String[] ON = {
            ".GGGGGGGG.",
            "GGGGGGGGGG",
            "GGGGGGGWWG",
            "GGGGGGWWGG",
            "GWWGGWWGGG",
            "GGWWWWGGGG",
            "GGGWWGGGGG",
            "GGGGGGGGGG",
            "GGGGGGGGGG",
            ".GGGGGGGG."
    };
    private static final String[] OFF = {
            ".RRRRRRRR.",
            "RRRRRRRRRR",
            "RWWRRRRWWR",
            "RRWWRRWWRR",
            "RRRWWWWRRR",
            "RRRRWWRRRR",
            "RRRWWWWRRR",
            "RRWWRRWWRR",
            "RWWRRRRWWR",
            ".RRRRRRRR."
    };

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.of("fakechat", "status_icon"),
                (context, tickCounter) -> draw(context));
    }

    private static void draw(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String[] art = FakeChatClient.isEnabled() ? ON : OFF;
        int size = art.length * SCALE;
        int x0 = mc.getWindow().getScaledWidth() - size - MARGIN;
        int y0 = MARGIN + Y_OFFSET;

        for (int row = 0; row < art.length; row++) {
            for (int col = 0; col < art[row].length(); col++) {
                int color;
                switch (art[row].charAt(col)) {
                    case 'G' -> color = 0xFF2ECC40;
                    case 'R' -> color = 0xFFE74C3C;
                    case 'W' -> color = 0xFFFFFFFF;
                    default -> { continue; }
                }
                int x = x0 + col * SCALE;
                int y = y0 + row * SCALE;
                ctx.fill(x, y, x + SCALE, y + SCALE, color);
            }
        }
    }
}
