package readvisual.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.particle.ParticlesMode;

/**
 * Лёгкая оптимизация через настройки игры. Не заменяет Sodium/Lithium,
 * но даёт заметный прирост FPS одним переключателем. При выключении всё возвращается.
 */
public class Optimization {
    public static boolean particles = true, clouds = true, shadows = true, unlimitedFps = false;
    public static float viewDistance = 8, simDistance = 6;
    /** Дальность отрисовки мобов и предметов в блоках (игроки видны всегда). 128 и больше = без ограничения. */
    public static float entityRange = 64f;

    private static boolean applied;
    private static Integer oView, oSim, oFps;
    private static Boolean oShadows;
    private static ParticlesMode oParticles;
    private static CloudRenderMode oClouds;

    private static <T> void set(SimpleOption<T> o, T v) {
        if (!o.getValue().equals(v)) o.setValue(v);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.options == null) return;
        boolean on = Modules.OPTIMIZATION.enabled;
        if (on) apply(mc.options);
        else if (applied) restore(mc);
    }

    private static void apply(GameOptions o) {
        if (!applied) {
            oView = o.getViewDistance().getValue();
            oSim = o.getSimulationDistance().getValue();
            oFps = o.getMaxFps().getValue();
            oShadows = o.getEntityShadows().getValue();
            oParticles = o.getParticles().getValue();
            oClouds = o.getCloudRenderMode().getValue();
            applied = true;
        }
        set(o.getViewDistance(), Math.round(viewDistance));
        set(o.getSimulationDistance(), Math.round(simDistance));
        if (particles) set(o.getParticles(), ParticlesMode.MINIMAL);
        if (clouds) set(o.getCloudRenderMode(), CloudRenderMode.OFF);
        if (shadows) set(o.getEntityShadows(), false);
        if (unlimitedFps) set(o.getMaxFps(), 260);
    }

    public static void restore(MinecraftClient mc) {
        if (!applied || mc.options == null) return;
        GameOptions o = mc.options;
        set(o.getViewDistance(), oView);
        set(o.getSimulationDistance(), oSim);
        set(o.getMaxFps(), oFps);
        set(o.getEntityShadows(), oShadows);
        set(o.getParticles(), oParticles);
        set(o.getCloudRenderMode(), oClouds);
        applied = false;
    }
}
