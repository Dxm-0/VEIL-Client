package dev.veil.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

public final class VeilClient implements ClientModInitializer {
    private final ModuleRegistry modules = new ModuleRegistry();

    @Override
    public void onInitializeClient() {
        VeilConfig.load(modules);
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
