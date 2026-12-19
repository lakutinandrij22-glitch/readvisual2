package readvisual.gui;

import readvisual.Config;
import readvisual.module.Module;
import readvisual.module.Modules;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    private static final int COLS = 2, CW = 112, CH = 38, GAP = 8, HEAD = 22;
    private static final int GREEN = 0xFF3DDC6B, GRAY = 0xFF3A3F49;

    private final Map<Module, Float> anim = new HashMap<>();
    private final CloudPet cloud = new CloudPet();
    private final long start = System.currentTimeMillis();
    private long lastNanos = System.nanoTime();

    public ClickGuiScreen() {
        super(Text.literal("ReadVisual"));
        for (Module m : Modules.ALL) anim.put(m, m.enabled ? 1f : 0f);
    }

    private int rows() { return (Modules.ALL.size() + COLS - 1) / COLS; }
    private int panelW() { return COLS * CW + (COLS + 1) * GAP; }
    private int panelH() { return HEAD + GAP + rows() * (CH + GAP); }
    private int px() { return (width - panelW()) / 2; }
    private int py() { return (height - panelH()) / 2; }
    private int cx(int i) { return px() + GAP + (i % COLS) * (CW + GAP); }
    private int cy(int i) { return py() + HEAD + GAP + (i / COLS) * (CH + GAP); }

    private static int lerp(int a, int b, float k) {
        int r = (int) (((a >> 16) & 255) * (1 - k) + ((b >> 16) & 255) * k);
        int gr = (int) (((a >> 8) & 255) * (1 - k) + ((b >> 8) & 255) * k);
        int bl = (int) ((a & 255) * (1 - k) + (b & 255) * k);
        return 0xFF000000 | (r << 16) | (gr << 8) | bl;
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastNanos) / 1e9f);
        lastNanos = now;
        float t = (System.currentTimeMillis() - start) / 1000f;

        g.fill(0, 0, width, height, 0x66000000);
        g.fill(px(), py(), px() + panelW(), py() + panelH(), 0xEE101216);
        g.fill(px(), py(), px() + panelW(), py() + HEAD - 2, 0xFF14161B);
        g.fill(px(), py() + HEAD - 2, px() + panelW(), py() + HEAD - 1, GREEN);
        g.drawCenteredTextWithShadow(textRenderer, "READVISUAL", width / 2, py() + 7, 0xFFFFFFFF);

        for (int i = 0; i < Modules.ALL.size(); i++) {
            Module m = Modules.ALL.get(i);
            int x = cx(i), y = cy(i);
            boolean hover = mx >= x && mx < x + CW && my >= y && my < y + CH;

            float p = anim.get(m);
            p += ((m.enabled ? 1f : 0f) - p) * Math.min(1f, dt * 14f);
            anim.put(m, p);

            g.fill(x, y, x + CW, y + CH, hover ? 0xFF262A32 : 0xFF1B1E24);
            g.fill(x, y, x + 2, y + CH, lerp(0xFF2A2D33, GREEN, p)); // цветная полоска слева
            g.drawTextWithShadow(textRenderer, m.name, x + 9, y + 8, lerp(0xFFB5BAC4, 0xFFFFFFFF, p));
            if (m.settings != null)
                g.drawTextWithShadow(textRenderer, "ПКМ — настройки", x + 9, y + 22, 0xFF6C727D);

            // тумблер
            int tw = 28, th = 14, tx = x + CW - tw - 9, ty = y + (CH - th) / 2;
            int track = lerp(GRAY, GREEN, p);
            g.fill(tx + 1, ty, tx + tw - 1, ty + th, track);
            g.fill(tx, ty + 1, tx + tw, ty + th - 1, track);
            int kx = tx + 2 + Math.round((tw - th) * p);
            g.fill(kx + 1, ty + 2, kx + th - 3, ty + th - 2, 0xFFFFFFFF);
            g.fill(kx, ty + 3, kx + th - 2, ty + th - 3, 0xFFFFFFFF);
        }

        cloud.render(g, px() + panelW() - cloud.width() - 14, py() - cloud.height() + 3, t, dt);
        g.drawCenteredTextWithShadow(textRenderer, "ЛКМ — вкл/выкл   ПКМ — настройки",
                width / 2, py() + panelH() + 8, 0xFF8A8F98);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        for (int i = 0; i < Modules.ALL.size(); i++) {
            int x = cx(i), y = cy(i);
            if (mx >= x && mx < x + CW && my >= y && my < y + CH) {
                Module m = Modules.ALL.get(i);
                if (click.button() == 0) { m.toggle(); cloud.poke(); }
                else if (click.button() == 1 && m.settings != null) client.setScreen(m.settings.apply(this));
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
