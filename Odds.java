package pl.xmasbank.scratch.game;

/** Czysta matematyka szans - bez zaleznosci od Minecrafta. */
public final class Odds {
    private Odds() {}

    /** Szansa, ze k kolejnych odslonietych pol w siatce to bezpieczne pola. */
    public static double minesSurvive(int cells, int mines, int k) {
        double p = 1.0;
        for (int i = 0; i < k; i++) {
            p *= (double) (cells - mines - i) / (cells - i);
        }
        return p;
    }

    /** Mnozniki sprawiedliwe * RTP: wyplata = rtp / szansa. */
    public static double multiplier(double rtp, double surviveProbability) {
        return surviveProbability <= 0 ? 0 : rtp / surviveProbability;
    }

    public static double roadSurvive(double[] stageSurvive, int stagesCleared) {
        double p = 1.0;
        for (int i = 0; i < stagesCleared; i++) p *= stageSurvive[i];
        return p;
    }

    /** Wyplata z limitem maksymalnym. */
    public static long payout(long price, double multiplier, long maxPayout) {
        return Math.min(maxPayout, (long) Math.floor(price * multiplier));
    }
}
