package readvisual.gui;

import readvisual.module.SkySettings;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SkySettingsScreen extends Screen {
    private static final int W = 200, ROW = 26;
    private final Screen parent;
    private int dragging = -1;

    public SkySettingsScreen(Screen parent) { super(Text.literal("Custom Sky")); this.parent = parent; }

    private int px() { return (width - W) / 2; }
    private int py() { return height / 2 - 80; }
    private int rowY(int i) { return py() + 28 + i * ROW; }

    private boolean toggleValue(int i) {
        return switch (i) { case 0 -> SkySettings.aurora; case 1 -> SkySettings.galaxy; default -> SkySettings.shootingStars; };
    }
    private void flip(int i) {
        switch (i) { case 0 -> SkySettings.aurora ^= true; case 1 -> SkySettings.galaxy ^= true; default -> SkySettings.shootingStars ^= true; }
    }
    private float sliderValue(int i) {
        return switch (i) { case 0 -> SkySettings.auroraIntensity; case 1 -> SkySettings.galaxyBrightness; default -> SkySettings.starRate; };
    }
    private void setSlider(int i, float v) {
        v = Math.max(0, Math.min(1, v));
        switch (i) { case 0 -> SkySettings.auroraIntensity = v; case 1 -> SkySettings.galaxyBrightness = v; default -> SkySettings.starRate = v; }
    }
    private static final String[] NAMES = {"Северное сияние", "Галактика", "Звездопад"};

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
        g.fill(px() - 8, py(), px() + W + 8, py() + 28 + 3 * ROW * 2 - 20, 0xE0101216);
        g.drawCenteredTextWithShadow(textRenderer, "CUSTOM SKY", width / 2, py() + 8, 0xFFFFFFFF);

        for (int i = 0; i < 3; i++) {
            int y = rowY(i) + i * ROW; // каждая настройка: тумблер + слайдер под ним
            boolean on = toggleValue(i);
            g.fill(px(), y, px() + W, y + 16, on ? 0xFF1F5A35 : 0xFF2A2D33);
            g.drawTextWithShadow(textRenderer, NAMES[i] + (on ? ": ВКЛ" : ": ВЫКЛ"), px() + 6, y + 4,
                    on ? 0xFF3DDC6B : 0xFF8A8F98);
            int sy = y + 19;
            g.fill(px(), sy, px() + W, sy + 4, 0xFF2A2D33);
            g.fill(px(), sy, px() + (int) (W * sliderValue(i)), sy + 4, 0xFF3DDC6B);
        }
        g.drawCenteredTextWithShadow(textRenderer, "Esc — назад", width / 2, py() + 28 + 3 * ROW * 2 - 10, 0xFF8A8F98);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (int i = 0; i < 3; i++) {
            int y = rowY(i) + i * ROW;
            if (click.x() >= px() && click.x() <= px() + W) {
                if (click.y() >= y && click.y() <= y + 16) { flip(i); return true; }
                if (click.y() >= y + 17 && click.y() <= y + 25) {
                    dragging = i; setSlider(i, (float) ((click.x() - px()) / W)); return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging >= 0) { setSlider(dragging, (float) ((click.x() - px()) / W)); return true; }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) { dragging = -1; return super.mouseReleased(click); }

    @Override public void removed() { readvisual.Config.save(); }
    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
