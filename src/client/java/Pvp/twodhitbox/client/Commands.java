package Pvp.twodhitbox.client;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;

public class Commands {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            // Rejestrujemy komendę bazową "2DHB"
            dispatcher.register(ClientCommandManager.literal("2DHB")
                    .then(ClientCommandManager.literal("config")
                            .executes(context -> {
                                // Otwieranie GUI musi być zaplanowane w głównym wątku Minecrafta!
                                MinecraftClient.getInstance().send(() -> {
                                    MinecraftClient.getInstance().setScreen(new GUI());
                                });
                                return 1;
                            })
                    )
            );
        });
    }
}