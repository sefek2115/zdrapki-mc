package pl.xmasbank.scratch.net;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import pl.xmasbank.scratch.ScratchMod;

/** Pakiety zdrapek. Cala logika gry jest na serwerze; klient tylko rysuje i wysyla klikniecia. */
public final class ScratchNet {
    private ScratchNet() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ScratchMod.MOD_ID, path);
    }

    /** Serwer -> klient: otworz ekran zdrapki. */
    public record OpenPayload(boolean mines, String presetId, String title, int rows, int cols,
                              int stages, int mineCount, long price, long maxPayout) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<OpenPayload> TYPE = new CustomPacketPayload.Type<>(id("open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenPayload> CODEC = StreamCodec.of(
            (b, p) -> {
                b.writeBoolean(p.mines);
                b.writeUtf(p.presetId);
                b.writeUtf(p.title);
                b.writeVarInt(p.rows);
                b.writeVarInt(p.cols);
                b.writeVarInt(p.stages);
                b.writeVarInt(p.mineCount);
                b.writeVarLong(p.price);
                b.writeVarLong(p.maxPayout);
            },
            b -> new OpenPayload(b.readBoolean(), b.readUtf(), b.readUtf(), b.readVarInt(), b.readVarInt(),
                b.readVarInt(), b.readVarInt(), b.readVarLong(), b.readVarLong()));

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Serwer -> klient: aktualny stan gry. status: 0 trwa, 1 przegrana, 2 wygrana/wyplata. */
    public record StatePayload(int status, long revealedMask, long mineMask, int cleared,
                               int multX100, long payout, boolean canCashOut) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<StatePayload> TYPE = new CustomPacketPayload.Type<>(id("state"));
        public static final StatePayload EMPTY = new StatePayload(0, 0, 0, 0, 0, 0, false);
        public static final StreamCodec<RegistryFriendlyByteBuf, StatePayload> CODEC = StreamCodec.of(
            (b, p) -> {
                b.writeVarInt(p.status);
                b.writeVarLong(p.revealedMask);
                b.writeVarLong(p.mineMask);
                b.writeVarInt(p.cleared);
                b.writeVarInt(p.multX100);
                b.writeVarLong(p.payout);
                b.writeBoolean(p.canCashOut);
            },
            b -> new StatePayload(b.readVarInt(), b.readVarLong(), b.readVarLong(), b.readVarInt(),
                b.readVarInt(), b.readVarLong(), b.readBoolean()));

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Klient -> serwer: 0 = odkryj pole(arg=index) / nastepny etap, 1 = STOP (wyplata), 2 = zamknij. */
    public record ActionPayload(int action, int arg) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<ActionPayload> TYPE = new CustomPacketPayload.Type<>(id("action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ActionPayload> CODEC = StreamCodec.of(
            (b, p) -> { b.writeVarInt(p.action); b.writeVarInt(p.arg); },
            b -> new ActionPayload(b.readVarInt(), b.readVarInt()));

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(OpenPayload.TYPE, OpenPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(StatePayload.TYPE, StatePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ActionPayload.TYPE, ActionPayload.CODEC);
    }
}
