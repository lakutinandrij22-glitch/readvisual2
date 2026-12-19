package readvisual.gui;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

/** Главное меню ReadVisual: приветствие «Hello», затем экран с часами, дождём и док-панелью. */
public class ReadVisualMenuScreen extends Screen {
    private static final Identifier BG = Identifier.of("readvisual", "textures/gui/menu_bg.png");
    private static final int TEX_W = 1280, TEX_H = 720;
    private static final String[] HELLO = {"Hello", "Привет", "Hola", "Bonjour", "Ciao", "Hallo"};
    private static final float HELLO_STEP = 0.8f;
    private static boolean helloShown; // приветствие один раз за запуск игры

    private static final String[] NAMES = {"Одиночная игра", "Сетевая игра", "Настройки", "ReadVisual", "Выход"};
    private static final String[][] ICONS = {
            {"..####..", ".######.", ".######.", "..####..", "........", ".######.", "########", "########"},
            {"..####..", ".#.##.#.", "#..##..#", "########", "#..##..#", "#..##..#", ".#.##.#.", "..####.."},
            {"...##...", ".#.##.#.", "..####..", "###..###", "###..###", "..####..", ".#.##.#.", "...##..."},
            {"###.###.", "###.###.", "###.###.", "........", "###.###.", "###.###.", "###.###.", "........"},
            {"...##...", ".#.##.#.", "#..##..#", "#..##..#", "#......#", ".#....#.", "..####..", "........"}};

    private static final int BTN = 28, GAP = 12, RAIN = 170;

    private long start = System.currentTimeMillis();
    private long lastNanos = System.nanoTime();
    private final boolean intro;
    private final Random rnd = new Random();
    private float[] rx, ry, rv, rl;

    public ReadVisualMenuScreen() {
        super(Text.literal("ReadVisual"));
        intro = !helloShown;
        helloShown = true;
    }

    @Override
    protected void init() {
        rx = new float[RAIN]; ry = new float[RAIN]; rv = new float[RAIN]; rl = new float[RAIN];
        for (int i = 0; i < RAIN; i++) respawn(i, true);
    }

    private void respawn(int i, boolean anywhere) {
        rx[i] = rnd.nextFloat() * (width + 40) - 20;
        ry[i] = anywhere ? rnd.nextFloat() * height : -rnd.nextFloat() * 40;
        rv[i] = 260 + rnd.nextFloat() * 220;
        rl[i] = 8 + rnd.nextFloat() * 14;
    }

    private float introLen() { return intro ? HELLO.length * HELLO_STEP : 0f; }
    private static int argb(float a, int rgb) { return ((int) (Math.max(0, Math.min(1, a)) * 255) << 24) | (rgb & 0xFFFFFF); }

    private int btnX(int i) {
        int total = NAMES.length * BTN + (NAMES.length - 1) * GAP;
        return (width - total) / 2 + i * (BTN + GAP);
    }
    private int btnY() { return height - 54; }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastNanos) / 1e9f);
        lastNanos = nowN;
        float t = (System.currentTimeMillis() - start) / 1000f;

        g.drawTexture(RenderPipelines.GUI_TEXTURED, BG, 0, 0, 0f, 0f, width, height, TEX_W, TEX_H, TEX_W, TEX_H);
        g.fill(0, 0, width, height, 0x55000000);
        drawRain(g, dt);

        if (t < introLen()) drawHello(g, t);
        else drawMenu(g, mx, my, t - introLen());
    }

    private void drawRain(DrawContext g, float dt) {
        for (int i = 0; i < RAIN; i++) {
            ry[i] += rv[i] * dt;
            rx[i] -= rv[i] * dt * 0.12f;
            if (ry[i] > height) respawn(i, false);
            int x = (int) rx[i], y = (int) ry[i], seg = Math.max(2, (int) (rl[i] / 3));
            int col = argb(0.30f + 0.25f * (rv[i] - 260) / 220f, 0xB8C4D6);
            for (int s = 0; s < 3; s++) g.fill(x - s, y + s * seg, x - s + 1, y + (s + 1) * seg, col);
        }
    }

    private void drawScaled(DrawContext g, String text, float cx, float cy, float scale, int color) {
        Matrix3x2fStack m = g.getMatrices();
        m.pushMatrix();
        m.translate(cx, cy);
        m.scale(scale, scale);
        g.drawTextWithShadow(textRenderer, text, -textRenderer.getWidth(text) / 2, -4, color);
        m.popMatrix();
    }

    private void drawHello(DrawContext g, float t) {
        int idx = Math.min(HELLO.length - 1, (int) (t / HELLO_STEP));
        float local = (t % HELLO_STEP) / HELLO_STEP;
        float a = (float) Math.sin(Math.PI * local);
        if (a > 0.03f) drawScaled(g, HELLO[idx], width / 2f, height / 2f, 5f + local * 0.6f, argb(a, 0xFFFFFF));
    }

    private String greeting() {
        int h = LocalTime.now().getHour();
        String g = h >= 5 && h < 12 ? "Доброе утро" : h < 18 && h >= 12 ? "Добрый день" : h >= 18 && h < 23 ? "Добрый вечер" : "Доброй ночи";
        return g + ", " + client.getSession().getUsername();
    }

    private void drawMenu(DrawContext g, int mx, int my, float tt) {
        float f = Math.min(1f, tt / 0.9f);
        int cy = (int) (height * 0.30f);

        drawScaled(g, greeting(), width / 2f, cy, 1.2f, argb(f * 0.9f, 0xFFFFFF));
        drawScaled(g, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), width / 2f, cy + 34, 5f, argb(f, 0xFFFFFF));
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru")));
        date = date.substring(0, 1).toUpperCase() + date.substring(1);
        drawScaled(g, date, width / 2f, cy + 62, 1f, argb(f * 0.7f, 0xFFFFFF));

        int hovered = -1;
        for (int i = 0; i < NAMES.length; i++) {
            int x = btnX(i), y = btnY();
            boolean hover = mx >= x && mx < x + BTN && my >= y && my < y + BTN;
            if (hover) hovered = i;
            g.fill(x, y, x + BTN, y + BTN, argb(f * (hover ? 0.55f : 0.28f), hover ? 0xFFFFFF : 0x9AA3B2));
            drawIcon(g, ICONS[i], x + (BTN - 16) / 2, y + (BTN - 16) / 2, argb(f, 0xFFFFFF));
        }
        if (hovered >= 0)
            g.drawCenteredTextWithShadow(textRenderer, NAMES[hovered], width / 2, btnY() - 14, argb(f, 0xFFFFFF));
        g.drawTextWithShadow(textRenderer, "ReadVisual 0.1.0", 6, height - 12, argb(f * 0.5f, 0xFFFFFF));
    }

    private void drawIcon(DrawContext g, String[] bitmap, int x, int y, int color) {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (bitmap[r].charAt(c) == '#') g.fill(x + c * 2, y + r * 2, x + c * 2 + 2, y + r * 2 + 2, color);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        float t = (System.currentTimeMillis() - start) / 1000f;
        if (t < introLen()) { start -= (long) ((introLen() - t) * 1000) + 1; return true; } // клик пропускает приветствие
        if (click.button() == 0) {
            for (int i = 0; i < NAMES.length; i++) {
                int x = btnX(i), y = btnY();
                if (click.x() >= x && click.x() < x + BTN && click.y() >= y && click.y() < y + BTN) {
                    switch (i) {
                        case 0 -> client.setScreen(new SelectWorldScreen(this));
                        case 1 -> client.setScreen(new MultiplayerScreen(this));
                        case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                        case 3 -> client.setScreen(new ClickGuiScreen());
                        default -> client.scheduleStop();
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
}
