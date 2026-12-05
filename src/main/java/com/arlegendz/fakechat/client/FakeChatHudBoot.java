package com.arlegendz.fakechat.client;

public class FakeChatHudBoot {
    public static void register() {
        try {
            FakeChatHud.register();
        } catch (Throwable t) {
            // HUD is cosmetic only; never crash the game because of it
        }
    }
}
