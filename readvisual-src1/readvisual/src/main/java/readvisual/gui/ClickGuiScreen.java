package readvisual.gui;

import readvisual.module.Module;
import readvisual.module.Modules;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {
    private static final int TILE = 64, GAP = 8, COLS = 3;
    private static final int BG = 0xE0101216, TILE_BG = 0xFF1B1E24, GREEN = 0xFF3DDC6B, GRAY = 0xFF8A8F98;

    public ClickGuiScreen() { super(Text.literal("ReadVisual")); }

    private int panelW() { return COLS * TILE + (COLS + 1) * GAP; }
    private int panelH() { return 24 + ((Modules.ALL.size() + COLS - 1) / COLS) * (TILE + 18 + GAP) + GAP; }
    private int px() { return (width - panelW()) / 2; }
    private int py() { return (height - panelH()) / 2; }
    private int tx(int i) { return px() + GAP + (i % COLS) * (TILE + GAP); }
    private int ty(int i) { return py() + 24 + (i / COLS) * (TILE + 18 + GAP); }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
        g.fill(px(), py(), px() + panelW(), py() + panelH(), BG);
        g.fill(px(), py(), px() + panelW(), py() + 20, 0xFF14161B);
        g.drawCenteredTextWithShadow(textRenderer, "READVISUAL", width / 2, py() + 6, 0xFFFFFFFF);

        for (int i = 0; i < Modules.ALL.size(); i++) {
            Module m = Modules.ALL.get(i);
            int x = tx(i), y = ty(i);
            boolean hover = mx >= x && mx < x + TILE && my >= y && my < y + TILE;
            g.fill(x, y, x + TILE, y + TILE, hover ? 0xFF262A32 : TILE_BG);
            g.drawCenteredTextWithShadow(textRenderer, m.icon, x + TILE / 2, y + TILE / 2 - 4,
                    m.enabled ? GREEN : GRAY);
            g.fill(x, y + TILE + 2, x + TILE, y + TILE + 16, m.enabled ? 0xFF1F5A35 : 0xFF2A2D33);
            g.drawCenteredTextWithShadow(textRenderer, m.name, x + TILE / 2, y + TILE + 5,
                    m.enabled ? GREEN : GRAY);
        }
        g.drawCenteredTextWithShadow(textRenderer, "ЛКМ — вкл/выкл   ПКМ — настройки",
                width / 2, py() + panelH() + 6, 0xFF8A8F98);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        for (int i = 0; i < Modules.ALL.size(); i++) {
            int x = tx(i), y = ty(i);
            if (mx >= x && mx < x + TILE && my >= y && my < y + TILE + 16) {
                Module m = Modules.ALL.get(i);
                if (click.button() == 0) m.toggle();
                else if (click.button() == 1 && m.settings != null)
                    client.setScreen(m.settings.apply(this));
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public void removed() { readvisual.Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
