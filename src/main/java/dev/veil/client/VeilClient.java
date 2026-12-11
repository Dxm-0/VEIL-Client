package dev.veil.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class VeilClient implements ClientModInitializer {
    private final ModuleRegistry modules = new ModuleRegistry();
    private KeyMapping openMenu;

    @Override
    public void onInitializeClient() {
        VeilConfig.load(modules);
        VeilFeatures.register(modules);
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("veil", "main")
        );
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.veil.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen instanceof VeilMenuScreen) client.setScreen(null);
                else client.setScreen(new VeilMenuScreen(modules));
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("veil")
                .then(ClientCommandManager.literal("list").executes(context -> {
                    context.getSource().sendFeedback(Component.literal("VEIL modules: " + String.join(", ", modules.names())));
                    return 1;
                }))
                .then(ClientCommandManager.literal("toggle")
                    .then(ClientCommandManager.argument("module", StringArgumentType.word()).executes(context -> {
                        String id = StringArgumentType.getString(context, "module");
                        if (!modules.names().contains(id)) {
                            context.getSource().sendError(Component.literal("Unknown module: " + id));
                            return 0;
                        }
                        modules.toggle(id);
                        VeilConfig.save(modules);
                        context.getSource().sendFeedback(Component.literal(id + " is now " + (modules.isEnabled(id) ? "ON" : "OFF")));
                        return 1;
                    }))
                )
            )
        );
    }
}
