package readvisual.gui;

import net.minecraft.client.gui.DrawContext;

/** Питомец Cloud: оранжевое облачко с ножками, которое качает головой. Прыгает, когда включают модуль. */
public class CloudPet {
    private static final String[] BODY = {
            "....###..##...",
            "...#####.####.",
            "..############",
            ".#############",
            ".#############",
            "..############",
            "...##########."};
    private static final int S = 3;
    private static final int ORANGE = 0xFFFF9A2E, LIGHT = 0xFFFFB85C, SHADE = 0xFFE0781A, EYE = 0xFF2B1A0A;
    private static final float JUMP_TIME = 0.45f;
    private float jump;

    public void poke() { jump = JUMP_TIME; }

    public int width() { return 14 * S; }
    public int height() { return 9 * S; }

    /** x, y — левый верхний угол спрайта. */
    public void render(DrawContext g, int x, int y, float t, float dt) {
        int lift = 0;
        if (jump > 0) {
            jump = Math.max(0, jump - dt);
            lift = (int) (Math.sin((JUMP_TIME - jump) / JUMP_TIME * Math.PI) * 9);
        }
        y -= lift;

        // ножки
        for (int c : new int[]{4, 5, 9, 10})
            g.fill(x + c * S, y + 7 * S, x + (c + 1) * S, y + 9 * S, SHADE);

        boolean blink = (t % 3.6f) < 0.14f;
        for (int r = 0; r < BODY.length; r++) {
            float k = (BODY.length - 1 - r) / (float) (BODY.length - 1); // верх качается сильнее
            int off = Math.round((float) Math.sin(t * 2.6) * 4.5f * k);
            int base = r == 0 ? LIGHT : (r >= 5 ? SHADE : ORANGE);
            for (int c = 0; c < BODY[r].length(); c++) {
                if (BODY[r].charAt(c) != '#') continue;
                boolean eye = (c == 5 || c == 9) && (blink ? r == 4 : (r == 3 || r == 4));
                g.fill(x + c * S + off, y + r * S, x + (c + 1) * S + off, y + (r + 1) * S, eye ? EYE : base);
            }
        }
    }
}
