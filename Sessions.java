package pl.xmasbank.scratch;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import pl.xmasbank.scratch.game.MinesGame;
import pl.xmasbank.scratch.game.Presets;
import pl.xmasbank.scratch.game.RoadGame;
import pl.xmasbank.scratch.net.ScratchNet;

/** Aktywne gry (po stronie serwera). Jedna gra na gracza. */
public final class Sessions {
    private Sessions() {}

    private static final SecureRandom RNG = new SecureRandom();
    private static final Map<UUID, Session> MAP = new HashMap<>();

    private static final class Session {
        final String presetId;
        final Presets.MinesPreset mp;
        final Presets.RoadPreset rp;
        final MinesGame mg;
        final RoadGame rg;

        Session(String id, Presets.MinesPreset mp, Presets.RoadPreset rp) {
            this.presetId = id;
            this.mp = mp;
            this.rp = rp;
            this.mg = mp != null ? new MinesGame(mp, RNG) : null;
            this.rg = rp != null ? new RoadGame(rp) : null;
        }

        int progress() { return mg != null ? mg.safeRevealed() : rg.cleared(); }
        long price() { return mp != null ? mp.price() : rp.price(); }
    }

    public static boolean has(ServerPlayer p) { return MAP.containsKey(p.getUUID()); }

    /** Startuje nowa gre albo wznawia istniejaca. @return true = nowa gra (karta ma byc zuzyta). */
    public static boolean start(ServerPlayer p, String presetId) {
        Session s = MAP.get(p.getUUID());
        if (s != null) {
            open(p, s);
            return false;
        }
        Presets.MinesPreset mp = Presets.mines(presetId);
        Presets.RoadPreset rp = mp == null ? Presets.road(presetId) : null;
        if (mp == null && rp == null) return false;
        s = new Session(presetId, mp, rp);
        MAP.put(p.getUUID(), s);
        open(p, s);
        return true;
    }

    public static void resume(ServerPlayer p) {
        Session s = MAP.get(p.getUUID());
        if (s != null) open(p, s);
    }

    private static void open(ServerPlayer p, Session s) {
        ScratchNet.OpenPayload o = s.mp != null
            ? new ScratchNet.OpenPayload(true, s.presetId, s.mp.name(), s.mp.rows(), s.mp.cols(), 0, s.mp.mines(), s.mp.price(), s.mp.maxPayout())
            : new ScratchNet.OpenPayload(false, s.presetId, s.rp.name(), 0, 0, s.rp.stages(), 0, s.rp.price(), s.rp.maxPayout());
        ServerPlayNetworking.send(p, o);
        sendState(p, s);
    }

    private static void sendState(ServerPlayer p, Session s) {
        ServerPlayNetworking.send(p, state(s));
    }

    private static ScratchNet.StatePayload state(Session s) {
        if (s.mg != null) {
            MinesGame g = s.mg;
            long rev = 0, mm = 0;
            for (int i = 0; i < s.mp.cells(); i++) {
                if (g.isRevealed(i)) rev |= 1L << i;
                if (g.isMine(i)) mm |= 1L << i;
            }
            int st = switch (g.status()) { case RUNNING -> 0; case LOST -> 1; default -> 2; };
            return new ScratchNet.StatePayload(st, rev, mm, g.safeRevealed(),
                (int) Math.round(g.currentMultiplier() * 100), g.currentPayout(), g.canCashOut());
        }
        RoadGame g = s.rg;
        int st = switch (g.status()) { case RUNNING -> 0; case CRASHED -> 1; default -> 2; };
        return new ScratchNet.StatePayload(st, 0, 0, g.cleared(),
            (int) Math.round(g.currentMultiplier() * 100), g.currentPayout(), g.canCashOut());
    }

    public static void onAction(ServerPlayer p, int action, int arg) {
        Session s = MAP.get(p.getUUID());
        if (s == null) return;
        switch (action) {
            case 0 -> {
                if (s.mg != null) s.mg.reveal(arg); else s.rg.next(RNG);
                afterMove(p, s);
            }
            case 1 -> {
                long amount = s.mg != null ? s.mg.cashOut() : s.rg.cashOut();
                if (amount > 0) win(p, s, amount); else sendState(p, s);
            }
            case 2 -> close(p, s, true);
            default -> { }
        }
    }

    private static void afterMove(ServerPlayer p, Session s) {
        boolean lost = s.mg != null ? s.mg.status() == MinesGame.Status.LOST : s.rg.status() == RoadGame.Status.CRASHED;
        boolean won = s.mg != null ? s.mg.status() == MinesGame.Status.WON_ALL : s.rg.status() == RoadGame.Status.FINISHED;
        if (lost) {
            sendState(p, s);
            MAP.remove(p.getUUID());
            p.sendSystemMessage(Component.literal(s.mg != null
                ? "§c[Zdrapka] §fMina! Przegrana."
                : "§c[Zdrapka] §fAwaria silnika! Przegrana."));
        } else if (won) {
            long amount = s.mg != null ? s.mg.cashOut() : s.rg.cashOut();
            win(p, s, amount);
        } else {
            sendState(p, s);
        }
    }

    private static void win(ServerPlayer p, Session s, long amount) {
        MAP.remove(p.getUUID());
        ScratchMod.BANK.deposit(p, amount, "Zdrapka: wygrana " + amount, "Zdrapka: wygrana!");
        sendState(p, s);
        p.sendSystemMessage(Component.literal("§a[Zdrapka] §fWygrana §e" + amount + " §fmonet trafila na konto."));
    }

    /** Zamkniecie ekranu / rozlaczenie: bez postepu zwraca karte, z postepem robi auto-wyplate (jesli mozna). */
    private static void close(ServerPlayer p, Session s, boolean notify) {
        MAP.remove(p.getUUID());
        if (s.progress() == 0) {
            var item = Cards.get(s.presetId);
            if (item != null) {
                ItemStack st = new ItemStack(item);
                if (!p.getInventory().add(st) || !st.isEmpty()) p.drop(st, false);
            }
            return;
        }
        long amount = s.mg != null ? s.mg.cashOut() : s.rg.cashOut();
        if (amount > 0) {
            ScratchMod.BANK.deposit(p, amount, "Zdrapka: wygrana " + amount, notify ? "Zdrapka: wygrana!" : "");
            if (notify) p.sendSystemMessage(Component.literal("§a[Zdrapka] §fWyplacono §e" + amount + " §fmonet."));
        } else if (notify) {
            p.sendSystemMessage(Component.literal("§c[Zdrapka] §fPrzerwana gra - brak wyplaty."));
        }
    }

    public static void onDisconnect(ServerPlayer p) {
        Session s = MAP.get(p.getUUID());
        if (s != null) close(p, s, false);
    }
}
