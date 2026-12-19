package readvisual.gui;

import readvisual.Config;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Универсальный экран настроек: тумблеры, слайдеры, кнопки и подсказки. */
public class GenericSettingsScreen extends Screen {
    public record Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {}
    public record Slider(String label, float min, float max, Supplier<Float> get, Consumer<Float> set) {}
    public record Button(String label, Runnable action) {}
    public record Label(String text) {}

    private static final int W = 210, GREEN = 0xFF3DDC6B;
    private final Screen parent;
    private final String title;
    private final List<Object> rows;
    private int dragging = -1;

    public GenericSettingsScreen(Screen parent, String title, List<Object> rows) {
        super(Text.literal(title));
        this.parent = parent; this.title = title; this.rows = rows;
    }

    private int rowH(Object r) { return r instanceof Slider ? 30 : 22; }
    private int px() { return (width - W) / 2; }
    private int totalH() { int h = 0; for (Object r : rows) h += rowH(r); return h; }
    private int top() { return Math.max(8, (height - totalH() - 40) / 2); }
    private int rowY(int idx) { int y = top() + 26; for (int i = 0; i < idx; i++) y += rowH(rows.get(i)); return y; }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x88000000);
        g.fill(px() - 10, top(), px() + W + 10, top() + 26 + totalH() + 22, 0xE0101216);
        g.drawCenteredTextWithShadow(textRenderer, title, width / 2, top() + 9, 0xFFFFFFFF);

        for (int i = 0; i < rows.size(); i++) {
            Object r = rows.get(i);
            int y = rowY(i);
            if (r instanceof Toggle t) {
                boolean on = t.get().getAsBoolean();
                g.fill(px(), y, px() + W, y + 18, on ? 0xFF1F5A35 : 0xFF2A2D33);
                g.drawTextWithShadow(textRenderer, t.label() + (on ? ": ВКЛ" : ": ВЫКЛ"), px() + 6, y + 5, on ? GREEN : 0xFF8A8F98);
            } else if (r instanceof Slider s) {
                float v = s.get().get();
                float k = (v - s.min()) / (s.max() - s.min());
                g.drawTextWithShadow(textRenderer, s.label() + ": " + String.format("%.2f", v), px(), y + 1, 0xFFDDDDDD);
                g.fill(px(), y + 14, px() + W, y + 19, 0xFF2A2D33);
                g.fill(px(), y + 14, px() + (int) (W * k), y + 19, GREEN);
            } else if (r instanceof Button b) {
                boolean hover = mx >= px() && mx < px() + W && my >= y && my < y + 18;
                g.fill(px(), y, px() + W, y + 18, hover ? 0xFF3A3F49 : 0xFF2A2D33);
                g.drawCenteredTextWithShadow(textRenderer, b.label(), width / 2, y + 5, 0xFFFFFFFF);
            } else if (r instanceof Label l) {
                g.drawTextWithShadow(textRenderer, l.text(), px(), y + 5, 0xFF8A8F98);
            }
        }
        g.drawCenteredTextWithShadow(textRenderer, "Esc — назад", width / 2, top() + 26 + totalH() + 7, 0xFF8A8F98);
    }

    private void applySlider(Slider s, double mouseX) {
        float k = (float) Math.max(0, Math.min(1, (mouseX - px()) / W));
        s.set().accept(s.min() + (s.max() - s.min()) * k);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (mx >= px() && mx <= px() + W) {
            for (int i = 0; i < rows.size(); i++) {
                int y = rowY(i);
                Object r = rows.get(i);
                if (r instanceof Toggle t && my >= y && my <= y + 18) { t.set().accept(!t.get().getAsBoolean()); return true; }
                if (r instanceof Button b && my >= y && my <= y + 18) { b.action().run(); return true; }
                if (r instanceof Slider s && my >= y + 10 && my <= y + 24) { dragging = i; applySlider(s, mx); return true; }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging >= 0 && rows.get(dragging) instanceof Slider s) { applySlider(s, click.x()); return true; }
        return super.mouseDragged(click, dx, dy);
    }

    @Override public boolean mouseReleased(Click click) { dragging = -1; return super.mouseReleased(click); }
    @Override public void removed() { Config.save(); }
    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
