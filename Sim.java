import pl.xmasbank.scratch.game.*;
import java.util.*;

public class Sim {
    public static void main(String[] a) {
        var rng = new Random(42);
        int N = 400_000;
        System.out.println("== MINY: strategia 'STOP po k polach' ==");
        for (var p : Presets.MINES) {
            int max = p.cells() - p.mines();
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-14s ", p.id()));
            for (int k : new int[]{1, 2, 3, 5, 8, max}) {
                if (k > max) continue;
                double pr = Odds.minesSurvive(p.cells(), p.mines(), k);
                double m = Odds.multiplier(p.rtp(), pr);
                boolean ok = m >= p.minCashoutMult();
                long pay = Odds.payout(p.price(), m, p.maxPayout());
                sb.append(String.format("k=%d: P=%.1f%% x%.2f $%d%s | ", k, pr*100, m, pay, ok ? "" : "(blok)"));
            }
            System.out.println(sb);
        }
        System.out.println("== MONTE CARLO (zwrot/cena, gracz stopuje przy 1. dozwolonym STOP) ==");
        for (var p : Presets.MINES) {
            long paid = 0;
            for (int i = 0; i < N; i++) {
                var g = new MinesGame(p, rng);
                int idx = 0; int[] order = new int[p.cells()];
                for (int j = 0; j < order.length; j++) order[j] = j;
                for (int j = order.length - 1; j > 0; j--) { int r = rng.nextInt(j+1); int t = order[j]; order[j]=order[r]; order[r]=t; }
                while (g.status() == MinesGame.Status.RUNNING) {
                    if (g.canCashOut()) { paid += g.cashOut(); break; }
                    g.reveal(order[idx++]);
                }
                if (g.status() == MinesGame.Status.WON_ALL) paid += g.cashOut();
            }
            System.out.printf("%-14s zwrot %.1f%% ceny%n", p.id(), 100.0 * paid / ((double) N * p.price()));
        }
        System.out.println("== LAST ROAD: P(przejazd n etapow) i wyplata ==");
        for (var p : Presets.ROAD) {
            StringBuilder sb = new StringBuilder(String.format("%-11s ", p.id()));
            for (int n = 1; n <= p.stages(); n++) {
                double pr = Odds.roadSurvive(p.stageSurvive(), n);
                double m = Odds.multiplier(p.rtp(), pr);
                sb.append(String.format("%d:%.1f%% x%.2f $%d | ", n, pr*100, m, Odds.payout(p.price(), m, p.maxPayout())));
            }
            System.out.println(sb);
        }
    }
}
