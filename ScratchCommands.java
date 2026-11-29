package pl.xmasbank.scratch.cmd;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import pl.xmasbank.scratch.Sessions;

/** /zdrapka wznow - wraca do przerwanej gry (np. po przypadkowym zamknieciu ekranu). */
public final class ScratchCommands {
    private ScratchCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("zdrapka")
            .then(Commands.literal("wznow").executes(ScratchCommands::resume)));
    }

    private static int resume(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer p = ctx.getSource().getPlayerOrException();
        if (!Sessions.has(p)) {
            ctx.getSource().sendFailure(Component.literal("Nie masz otwartej zdrapki."));
            return 0;
        }
        Sessions.resume(p);
        return 1;
    }
}
