package pl.xmasbank.scratch.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import pl.xmasbank.scratch.net.ScratchNet;

public class ScratchClient implements ClientModInitializer {
    /** Ostatni stan gry odebrany z serwera. */
    public static ScratchNet.StatePayload state = ScratchNet.StatePayload.EMPTY;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ScratchNet.OpenPayload.TYPE, (payload, context) -> {
            state = ScratchNet.StatePayload.EMPTY;
            Minecraft.getInstance().setScreen(new ScratchScreen(payload));
        });
        ClientPlayNetworking.registerGlobalReceiver(ScratchNet.StatePayload.TYPE,
            (payload, context) -> state = payload);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> state = ScratchNet.StatePayload.EMPTY);
    }
}
