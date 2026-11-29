package pl.xmasbank.scratch.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Presety zdrapek, w skali ekonomii xmasbank (start 20 monet, +5/godz., +15 za 250 blokow).
 * Tania = 10 monet, droga = 50. RTP celowo niski: monety maja byc BARDZO trudne do zdobycia.
 * Docelowo ladowane z JSON (laptop admina).
 */
public final class Presets {
    private Presets() {}

    public enum Difficulty { EASY, MEDIUM, HARD, EXTREME }

    public record MinesPreset(String id, String name, Difficulty difficulty,
                              int rows, int cols, int mines,
                              long price, double rtp, long maxPayout,
                              double minCashoutMult) {
        public int cells() { return rows * cols; }
    }

    public record RoadPreset(String id, String name, Difficulty difficulty,
                             double[] stageSurvive,
                             long price, double rtp, long maxPayout,
                             double minCashoutMult) {
        public int stages() { return stageSurvive.length; }
    }

    public static final List<MinesPreset> MINES = List.of(
        new MinesPreset("mines_cheap_1",  "Tania Zdrapka \"Miny\" 1 mina",   Difficulty.EASY,    5, 5,  1, 10, 0.50,  40, 1.0),
        new MinesPreset("mines_cheap_5",  "Tania Zdrapka \"Miny\" 5 min",    Difficulty.MEDIUM,  5, 5,  5, 10, 0.55,  80, 1.0),
        new MinesPreset("mines_cheap_10", "Tania Zdrapka \"Miny\" 10 min",   Difficulty.HARD,    5, 5, 10, 10, 0.60, 150, 1.0),
        new MinesPreset("mines_cheap_24", "Tania Zdrapka \"Miny\" 24 miny",  Difficulty.EXTREME, 5, 5, 24, 10, 0.60, 150, 1.0),
        new MinesPreset("mines_exp_1",    "Droga Zdrapka \"Miny\" 1 mina",   Difficulty.EASY,    5, 5,  1, 50, 0.55, 200, 1.0),
        new MinesPreset("mines_exp_5",    "Droga Zdrapka \"Miny\" 5 min",    Difficulty.MEDIUM,  5, 5,  5, 50, 0.60, 400, 1.0),
        new MinesPreset("mines_exp_10",   "Droga Zdrapka \"Miny\" 10 min",   Difficulty.HARD,    5, 5, 10, 50, 0.65, 800, 1.0),
        new MinesPreset("mines_exp_24",   "Droga Zdrapka \"Miny\" 24 miny",  Difficulty.EXTREME, 5, 5, 24, 50, 0.65, 800, 1.0)
    );

    public static final List<RoadPreset> ROAD = List.of(
        new RoadPreset("road_cheap", "Tania Zdrapka \"Last Road\"", Difficulty.MEDIUM,
            new double[]{0.85, 0.80, 0.75, 0.70, 0.65, 0.60, 0.55, 0.50},
            10, 0.55, 150, 1.0),
        new RoadPreset("road_exp", "Droga Zdrapka \"Last Road\"", Difficulty.HARD,
            new double[]{0.80, 0.75, 0.70, 0.65, 0.60, 0.55, 0.50, 0.45},
            50, 0.65, 800, 1.0)
    );

    public static MinesPreset mines(String id) {
        for (MinesPreset p : MINES) if (p.id().equals(id)) return p;
        return null;
    }

    public static RoadPreset road(String id) {
        for (RoadPreset p : ROAD) if (p.id().equals(id)) return p;
        return null;
    }

    public static List<String> allIds() {
        List<String> ids = new ArrayList<>();
        for (MinesPreset p : MINES) ids.add(p.id());
        for (RoadPreset p : ROAD) ids.add(p.id());
        return ids;
    }

    public static long price(String id) {
        MinesPreset m = mines(id);
        if (m != null) return m.price();
        RoadPreset r = road(id);
        return r == null ? 0 : r.price();
    }

    public static String name(String id) {
        MinesPreset m = mines(id);
        if (m != null) return m.name();
        RoadPreset r = road(id);
        return r == null ? id : r.name();
    }
}
