package com.arlegendz.fakechat.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class FakeChatClient implements ClientModInitializer {
    public static KeyBinding toggleKey;
    private static boolean enabled = true;

    public static boolean isEnabled() {
        return enabled;
    }

    private static SuggestionProvider<FabricClientCommandSource> names(boolean withPublic) {
        return (ctx, builder) -> {
            List<String> list = new ArrayList<>();
            if (withPublic) list.add("public");
            var handler = MinecraftClient.getInstance().getNetworkHandler();
            if (handler != null) {
                for (PlayerListEntry e : handler.getPlayerList()) {
                    list.add(e.getProfile().name());
                }
            }
            return CommandSource.suggestMatching(list, builder);
        };
    }

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fakechat.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyBinding.Category.create(Identifier.of("fakechat", "general"))));

        FakeChatHudBoot.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("FakeChat: " + (enabled ? "ON" : "OFF"))
                                    .formatted(enabled ? Formatting.GREEN : Formatting.RED),
                            true);
                }
            }
        });

        // /fc <as> <public|player> <message>
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("fc")
                        .then(ClientCommandManager.argument("as", StringArgumentType.word())
                                .suggests(names(false))
                                .then(ClientCommandManager.argument("to", StringArgumentType.word())
                                        .suggests(names(true))
                                        .then(ClientCommandManager.argument("msg", StringArgumentType.greedyString())
                                                .executes(ctx -> {
                                                    MinecraftClient mc = MinecraftClient.getInstance();
                                                    if (!enabled) {
                                                        mc.inGameHud.getChatHud().addMessage(
                                                                Text.literal("FakeChat is OFF (press K to turn on)")
                                                                        .formatted(Formatting.RED));
                                                        return 0;
                                                    }
                                                    String as = StringArgumentType.getString(ctx, "as");
                                                    String to = StringArgumentType.getString(ctx, "to");
                                                    String msg = StringArgumentType.getString(ctx, "msg");

                                                    if (to.equalsIgnoreCase("public")) {
                                                        mc.inGameHud.getChatHud().addMessage(
                                                                Text.literal("<" + as + "> " + msg));
                                                    } else {
                                                        String me = mc.getSession().getUsername();
                                                        String target = to.equalsIgnoreCase(me) ? "you" : to;
                                                        mc.inGameHud.getChatHud().addMessage(
                                                                Text.literal(as + " whispers to " + target + ": " + msg)
                                                                        .formatted(Formatting.GRAY, Formatting.ITALIC));
                                                    }
                                                    return 1;
                                                }))))));
    }
}
