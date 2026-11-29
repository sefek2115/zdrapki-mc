package pl.xmasbank.scratch.game;

import java.util.random.RandomGenerator;

/** Stan jednej gry Last Road (serwer). Kazdy etap: awaria silnika albo +km. */
public final class RoadGame {
    public enum Status { RUNNING, CRASHED, CASHED_OUT, FINISHED }

    private final Presets.RoadPreset preset;
    private int cleared;
    private Status status = Status.RUNNING;

    public RoadGame(Presets.RoadPreset preset) { this.preset = preset; }

    public Status status() { return status; }
    public int cleared() { return cleared; }

    /** Otwiera kolejny etap. @return true = przejechany. */
    public boolean next(RandomGenerator rng) {
        if (status != Status.RUNNING) return false;
        if (rng.nextDouble() < preset.stageSurvive()[cleared]) {
            cleared++;
            if (cleared == preset.stages()) status = Status.FINISHED;
            return true;
        }
        status = Status.CRASHED;
        return false;
    }

    public double currentMultiplier() {
        if (cleared == 0) return 0;
        return Odds.multiplier(preset.rtp(), Odds.roadSurvive(preset.stageSurvive(), cleared));
    }

    public boolean canCashOut() {
        return status == Status.RUNNING && cleared > 0 && currentMultiplier() >= preset.minCashoutMult();
    }

    public long currentPayout() {
        if (status == Status.CRASHED) return 0;
        return Odds.payout(preset.price(), currentMultiplier(), preset.maxPayout());
    }

    public long cashOut() {
        if (status == Status.FINISHED) return currentPayout();
        if (!canCashOut()) return 0;
        status = Status.CASHED_OUT;
        return currentPayout();
    }
}
