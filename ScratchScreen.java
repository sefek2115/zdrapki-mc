package pl.xmasbank.scratch.client;

import java.util.Locale;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import pl.xmasbank.scratch.net.ScratchNet;

/** Ekran zdrapki (Miny / Last Road) w swiatecznym stylu. Tylko rysuje - gre prowadzi serwer. */
public class ScratchScreen extends Screen {
    private static final int W = 190, H = 216;
    private static final int PANEL = 0xE0123A2A, BORDER = 0xFFC62E3A;
    private static final int[] BULBS = {0xFFE53935, 0xFF43A047, 0xFFFFC107, 0xFF1E88E5};
    private static final int[] KM = {20, 20, 50, 20, 20, 50, 20, 20};

    // przyciski (lokalne wspolrzedne)
    private static final int BX = 15, BW = 160, BH = 18, STOP_Y = 192, NEXT_Y = 170;
    // mines
    private static final int CELL = 26, GAP = 3, GRID_Y = 44;
    // road
    private static final int RW = 38, RH = 34, RGAP = 6, ROAD_Y1 = 70, ROAD_Y2 = 118;

    private final ScratchNet.OpenPayload open;
    private float s = 1f;
    private int ox, oy;

    public ScratchScreen(ScratchNet.OpenPayload open) {
        super(Component.literal(open.title()));
        this.open = open;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    /** Zwykle ESC nie zamyka gry w trakcie (zeby nie stracic postepu przez przypadek) - sluzy do tego STOP. */
    @Override
    public boolean shouldCloseOnEsc() {
        var st = ScratchClient.state;
        return st.status() != 0 || st.cleared() == 0;
    }

    @Override
    public void onClose() {
        if (ScratchClient.state.status() == 0) {
            ClientPlayNetworking.send(new ScratchNet.ActionPayload(2, 0));
        }
        super.onClose();
    }

    // ---------- prymitywy ----------

    private static void rect(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        if (w > 0 && h > 0) g.fill(x, y, x + w, y + h, c);
    }

    /** Prostokat ze sciętymi rogami (styl pixel-art). */
    private static void pix(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        rect(g, x + 1, y, w - 2, h, c);
        rect(g, x, y + 1, w, h - 2, c);
    }

    private static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        rect(g, x + 1, y, w - 2, 1, c);
        rect(g, x + 1, y + h - 1, w - 2, 1, c);
        rect(g, x, y + 1, 1, h - 2, c);
        rect(g, x + w - 1, y + 1, 1, h - 2, c);
    }

    private static boolean in(int px, int py, int x, int y, int w, int h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    private void center(GuiGraphicsExtractor g, String t, int cx, int y, int color) {
        g.text(this.font, t, cx - this.font.width(t) / 2, y, color, true);
    }

    private void garland(GuiGraphicsExtractor g, long now) {
        for (int x = 8; x < W - 8; x++) {
            int y = 3 + (int) (2.5 * Math.abs(Math.sin((x - 8) * Math.PI / 28.0)));
            rect(g, x, y, 1, 1, 0xFF4A6B58);
        }
        for (int k = 0; 14 + 14 * k <= W - 12; k++) {
            int bx = 14 + 14 * k;
            int y = 3 + (int) (2.5 * Math.abs(Math.sin((bx - 8) * Math.PI / 28.0)));
            int c = BULBS[k % 4];
            boolean on = ((now / 450 + k) % 3) != 0;
            if (!on) c = 0xFF000000 | ((c >> 1) & 0x7F7F7F);
            rect(g, bx - 1, y + 1, 3, 4, c);
            if (on) rect(g, bx, y + 1, 1, 1, 0xFFFFFFFF);
        }
    }

    private void button(GuiGraphicsExtractor g, int y, String label, int fill, boolean enabled, boolean hover) {
        int c = !enabled ? 0xFF3A4A44 : hover ? fill + 0x00202020 : fill;
        pix(g, BX, y, BW, BH, c);
        frame(g, BX, y, BW, BH, enabled ? 0xFFFFFFFF : 0xFF5A6A64);
        center(g, label, BX + BW / 2, y + 5, enabled ? 0xFFFFFFFF : 0xFF8A9E96);
    }

    // ---------- geometria ----------

    private int cellX(int i) {
        int gridW = open.cols() * (CELL + GAP) - GAP;
        return (W - gridW) / 2 + (i % open.cols()) * (CELL + GAP);
    }

    private int cellY(int i) { return GRID_Y + (i / open.cols()) * (CELL + GAP); }

    private int roadX(int stage) {
        int total = 4 * RW + 3 * RGAP;
        int start = (W - total) / 2;
        int col = stage < 4 ? stage : 7 - stage;
        return start + col * (RW + RGAP);
    }

    private int roadY(int stage) { return stage < 4 ? ROAD_Y1 : ROAD_Y2; }

    // ---------- render ----------

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        var st = ScratchClient.state;

        g.fill(0, 0, this.width, this.height, 0xB0060F0C);
        s = Math.max(0.4f, Math.min(1.5f, Math.min((this.width - 20f) / W, (this.height - 20f) / H)));
        ox = (int) ((this.width - W * s) / 2f);
        oy = (int) ((this.height - H * s) / 2f);
        int lx = (int) ((mouseX - ox) / s);
        int ly = (int) ((mouseY - oy) / s);

        g.pose().pushMatrix();
        g.pose().translate((float) ox, (float) oy);
        g.pose().scale(s, s);

        pix(g, 0, 0, W, H, PANEL);
        frame(g, 0, 0, W, H, BORDER);
        garland(g, now);

        center(g, open.mines() ? "MINY" : "LAST ROAD", W / 2, 12, 0xFFFFFFFF);

        // linia statusu
        String l1;
        int c1 = 0xFFFFD54F;
        double mult = st.multX100() / 100.0;
        if (st.status() == 1) {
            l1 = open.mines() ? "MINA! PRZEGRANA" : "AWARIA SILNIKA!";
            c1 = 0xFFFF6B6B;
        } else if (st.status() == 2) {
            l1 = "WYGRANA +" + st.payout() + " monet";
            c1 = 0xFF7CE08F;
        } else if (st.cleared() == 0) {
            l1 = open.mines() ? "Zdrapuj pola, omijaj miny" : "Zjedz kolejne etapy";
            c1 = 0xFFD0DDD6;
        } else {
            l1 = String.format(Locale.ROOT, "x%.2f  =  %d monet", mult, st.payout());
        }
        center(g, l1, W / 2, 24, c1);
        String l2 = "Cena " + open.price() + "  |  Maks. " + open.maxPayout();
        center(g, l2, W / 2, 34, 0xFF8A9E96);

        if (open.mines()) drawMines(g, lx, ly, st, now); else drawRoad(g, lx, ly, st, now);

        boolean running = st.status() == 0;
        if (!open.mines() && running) {
            button(g, NEXT_Y, "Następny etap", 0xFFC62E3A, true, in(lx, ly, BX, NEXT_Y, BW, BH));
        }
        if (running) {
            boolean can = st.canCashOut();
            button(g, STOP_Y, can ? "STOP - " + st.payout() + " monet" : "STOP (za wcześnie)",
                0xFF22A04A, can, in(lx, ly, BX, STOP_Y, BW, BH));
        } else {
            button(g, STOP_Y, "Zamknij", 0xFF1E88E5, true, in(lx, ly, BX, STOP_Y, BW, BH));
        }

        g.pose().popMatrix();
    }

    private void drawMines(GuiGraphicsExtractor g, int lx, int ly, ScratchNet.StatePayload st, long now) {
        int n = open.rows() * open.cols();
        for (int i = 0; i < n; i++) {
            int x = cellX(i), y = cellY(i);
            boolean rev = ((st.revealedMask() >> i) & 1L) != 0;
            boolean mine = ((st.mineMask() >> i) & 1L) != 0;
            if (rev && !mine) {
                pix(g, x, y, CELL, CELL, 0xFF0F3D26);
                frame(g, x, y, CELL, CELL, 0xFF22A04A);
                center(g, "$", x + CELL / 2, y + 9, 0xFFFFD54F);
            } else if (mine) {
                pix(g, x, y, CELL, CELL, rev ? 0xFFB71C1C : 0xFF3A1414);
                frame(g, x, y, CELL, CELL, rev ? 0xFFFF6B6B : 0xFF7A2A2A);
                center(g, "X", x + CELL / 2, y + 9, rev ? 0xFFFFFFFF : 0xFFAA6666);
            } else {
                boolean hov = st.status() == 0 && in(lx, ly, x, y, CELL, CELL);
                pix(g, x, y, CELL, CELL, hov ? 0xFFB5C0BB : 0xFF9AA5A0);
                frame(g, x, y, CELL, CELL, ((i / open.cols() + i % open.cols()) & 1) == 0 ? 0xFFD32F2F : 0xFFFFFFFF);
                for (int k = 0; k < 14; k++) {
                    int px = x + 2 + (i * 31 + k * 17) % (CELL - 4);
                    int py = y + 2 + (i * 13 + k * 29) % (CELL - 4);
                    rect(g, px, py, 1, 1, 0xFFD6DEDA);
                }
            }
        }
    }

    private void drawRoad(GuiGraphicsExtractor g, int lx, int ly, ScratchNet.StatePayload st, long now) {
        int stages = open.stages();
        // laczniki
        for (int i = 0; i < stages - 1; i++) {
            int x1 = roadX(i) + RW / 2, y1 = roadY(i) + RH / 2;
            int x2 = roadX(i + 1) + RW / 2, y2 = roadY(i + 1) + RH / 2;
            int c = i < st.cleared() - 1 ? 0xFF4DD0E1 : 0xFF2A4A44;
            if (y1 == y2) rect(g, Math.min(x1, x2), y1 - 1, Math.abs(x2 - x1), 2, c);
            else rect(g, x1 - 1, y1, 2, y2 - y1, c);
        }
        for (int i = 0; i < stages; i++) {
            int x = roadX(i), y = roadY(i);
            int cx = x + RW / 2;
            if (i < st.cleared()) {
                pix(g, x, y, RW, RH, 0xFF0F3D26);
                frame(g, x, y, RW, RH, 0xFF22A04A);
                center(g, "+" + KM[i % KM.length], cx, y + 8, 0xFFFFFFFF);
                center(g, "KM", cx, y + 19, 0xFFFFFFFF);
            } else if (i == st.cleared() && st.status() == 1) {
                pix(g, x, y, RW, RH, 0xFF5A1414);
                frame(g, x, y, RW, RH, 0xFFFF6B6B);
                center(g, "AWARIA", cx, y + 13, 0xFFFF6B6B);
            } else {
                boolean next = i == st.cleared() && st.status() == 0;
                boolean pulse = next && ((now / 400) & 1) == 0;
                pix(g, x, y, RW, RH, 0xFF2B3A35);
                frame(g, x, y, RW, RH, pulse ? 0xFFFFD54F : 0xFF5A6A64);
                center(g, next ? "?" : Integer.toString(i + 1), cx, y + 13, next ? 0xFFFFD54F : 0xFF8A9E96);
            }
        }
    }

    // ---------- sterowanie ----------

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int lx = (int) ((event.x() - ox) / s);
        int ly = (int) ((event.y() - oy) / s);
        var st = ScratchClient.state;

        if (st.status() != 0) {
            if (in(lx, ly, BX, STOP_Y, BW, BH)) {
                this.onClose();
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }
        if (in(lx, ly, BX, STOP_Y, BW, BH)) {
            if (st.canCashOut()) ClientPlayNetworking.send(new ScratchNet.ActionPayload(1, 0));
            return true;
        }
        if (open.mines()) {
            int n = open.rows() * open.cols();
            for (int i = 0; i < n; i++) {
                if (in(lx, ly, cellX(i), cellY(i), CELL, CELL) && ((st.revealedMask() >> i) & 1L) == 0) {
                    ClientPlayNetworking.send(new ScratchNet.ActionPayload(0, i));
                    return true;
                }
            }
        } else if (in(lx, ly, BX, NEXT_Y, BW, BH)) {
            ClientPlayNetworking.send(new ScratchNet.ActionPayload(0, 0));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
