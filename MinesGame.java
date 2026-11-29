package pl.xmasbank.scratch.game;

import java.util.random.RandomGenerator;

/** Stan jednej gry w Miny. Tworzony i trzymany WYLACZNIE po stronie serwera. */
public final class MinesGame {
    public enum Status { RUNNING, LOST, CASHED_OUT, WON_ALL }

    private final Presets.MinesPreset preset;
    private final boolean[] mine;
    private final boolean[] revealed;
    private int safeRevealed;
    private Status status = Status.RUNNING;

    public MinesGame(Presets.MinesPreset preset, RandomGenerator rng) {
        this.preset = preset;
        int n = preset.cells();
        this.mine = new boolean[n];
        this.revealed = new boolean[n];
        int placed = 0;
        while (placed < preset.mines()) {
            int i = rng.nextInt(n);
            if (!mine[i]) { mine[i] = true; placed++; }
        }
    }

    public Status status() { return status; }
    public int safeRevealed() { return safeRevealed; }
    public boolean isRevealed(int i) { return revealed[i]; }
    public boolean isMine(int i) { return status != Status.RUNNING && mine[i]; }

    /** @return true gdy pole bezpieczne. */
    public boolean reveal(int index) {
        if (status != Status.RUNNING || index < 0 || index >= mine.length || revealed[index]) return true;
        revealed[index] = true;
        if (mine[index]) { status = Status.LOST; return false; }
        safeRevealed++;
        if (safeRevealed == preset.cells() - preset.mines()) status = Status.WON_ALL;
        return true;
    }

    public double currentMultiplier() {
        if (safeRevealed == 0) return 0;
        double p = Odds.minesSurvive(preset.cells(), preset.mines(), safeRevealed);
        return Odds.multiplier(preset.rtp(), p);
    }

    public boolean canCashOut() {
        return status == Status.RUNNING && safeRevealed > 0 && currentMultiplier() >= preset.minCashoutMult();
    }

    public long currentPayout() {
        if (status == Status.LOST) return 0;
        return Odds.payout(preset.price(), currentMultiplier(), preset.maxPayout());
    }

    /** @return kwota do wyplaty (0 jesli nie mozna). */
    public long cashOut() {
        if (status == Status.WON_ALL) return currentPayout();
        if (!canCashOut()) return 0;
        status = Status.CASHED_OUT;
        return currentPayout();
    }
}
