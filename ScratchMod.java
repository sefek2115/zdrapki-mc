package pl.xmasbank.scratch;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.xmasbank.scratch.bank.BankGateway;
import pl.xmasbank.scratch.bank.XmasBankAdapter;
import pl.xmasbank.scratch.cmd.ScratchCommands;
import pl.xmasbank.scratch.net.ScratchNet;

public class ScratchMod implements ModInitializer {
    public static final String MOD_ID = "scratchcards";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);
    public static final BankGateway BANK = new XmasBankAdapter();

    @Override
    public void onInitialize() {
        Cards.register();
        ScratchNet.register();

        ServerPlayNetworking.registerGlobalReceiver(ScratchNet.ActionPayload.TYPE,
            (payload, context) -> Sessions.onAction(context.player(), payload.action(), payload.arg()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Sessions.onDisconnect(handler.getPlayer()));
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> ScratchCommands.register(dispatcher));

        LOG.info("Swiateczne Zdrapki zaladowane");
    }
}
