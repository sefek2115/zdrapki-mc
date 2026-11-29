package pl.xmasbank.scratch.item;

import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import pl.xmasbank.scratch.Sessions;
import pl.xmasbank.scratch.game.Presets;

public class ScratchCardItem extends Item {
    private final String presetId;

    public ScratchCardItem(Item.Properties props, String presetId) {
        super(props);
        this.presetId = presetId;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (Sessions.start(sp, presetId)) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    private static Component line(String label, String value, ChatFormatting color) {
        return Component.literal(label + ": ").withStyle(ChatFormatting.GRAY)
            .append(Component.literal(value).withStyle(color));
    }

    private static Component diff(Presets.Difficulty d) {
        return switch (d) {
            case EASY -> line("Poziom", "Łatwy", ChatFormatting.GREEN);
            case MEDIUM -> line("Poziom", "Średni", ChatFormatting.YELLOW);
            case HARD -> line("Poziom", "Trudny", ChatFormatting.RED);
            case EXTREME -> line("Poziom", "Ekstremalny", ChatFormatting.DARK_RED);
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, TooltipDisplay display,
                                Consumer<Component> out, TooltipFlag flag) {
        Presets.MinesPreset m = Presets.mines(presetId);
        Presets.RoadPreset r = m == null ? Presets.road(presetId) : null;
        if (m != null) {
            out.accept(diff(m.difficulty()));
            out.accept(line("Siatka", m.cols() + "×" + m.rows() + " (" + m.cells() + " pól)", ChatFormatting.AQUA));
            out.accept(line("Miny", Integer.toString(m.mines()), ChatFormatting.RED));
            out.accept(line("Cena", m.price() + " monet", ChatFormatting.GOLD));
            out.accept(line("Maks. wygrana", m.maxPayout() + " monet", ChatFormatting.GREEN));
            out.accept(Component.literal(String.format(Locale.ROOT, "STOP możliwy od x%.2f", m.minCashoutMult()))
                .withStyle(ChatFormatting.DARK_GRAY));
        } else if (r != null) {
            out.accept(diff(r.difficulty()));
            out.accept(line("Etapy", Integer.toString(r.stages()), ChatFormatting.AQUA));
            out.accept(line("Ryzyko", "rośnie z każdym etapem", ChatFormatting.RED));
            out.accept(line("Cena", r.price() + " monet", ChatFormatting.GOLD));
            out.accept(line("Maks. wygrana", r.maxPayout() + " monet", ChatFormatting.GREEN));
        }
        out.accept(Component.literal("PPM: zdrapuj").withStyle(ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY));
    }
}
