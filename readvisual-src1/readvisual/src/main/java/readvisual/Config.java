package readvisual;

import net.fabricmc.loader.api.FabricLoader;
import readvisual.module.*;
import readvisual.module.Module;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Сохранение настроек в config/readvisual.properties. */
public class Config {
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("readvisual.properties"); }

    private static boolean b(Properties p, String k, boolean d) { return Boolean.parseBoolean(p.getProperty(k, String.valueOf(d))); }
    private static float f(Properties p, String k, float d) {
        try { return Float.parseFloat(p.getProperty(k, String.valueOf(d))); } catch (NumberFormatException e) { return d; }
    }

    public static void load() {
        Properties p = new Properties();
        try (var in = Files.newInputStream(file())) { p.load(in); } catch (IOException e) { return; }
        for (Module m : Modules.ALL) m.enabled = b(p, "module." + m.name, m.enabled);
        SkySettings.aurora = b(p, "sky.aurora", SkySettings.aurora);
        SkySettings.galaxy = b(p, "sky.galaxy", SkySettings.galaxy);
        SkySettings.shootingStars = b(p, "sky.shooting", SkySettings.shootingStars);
        SkySettings.auroraIntensity = f(p, "sky.auroraIntensity", SkySettings.auroraIntensity);
        SkySettings.galaxyBrightness = f(p, "sky.galaxyBrightness", SkySettings.galaxyBrightness);
        SkySettings.starRate = f(p, "sky.starRate", SkySettings.starRate);
        ViewModelSettings.x = f(p, "vm.x", 0); ViewModelSettings.y = f(p, "vm.y", 0);
        ViewModelSettings.z = f(p, "vm.z", 0); ViewModelSettings.scale = f(p, "vm.scale", 1);
        Optimization.particles = b(p, "opt.particles", Optimization.particles);
        Optimization.clouds = b(p, "opt.clouds", Optimization.clouds);
        Optimization.shadows = b(p, "opt.shadows", Optimization.shadows);
        Optimization.unlimitedFps = b(p, "opt.fps", Optimization.unlimitedFps);
        Optimization.viewDistance = f(p, "opt.view", Optimization.viewDistance);
        Optimization.simDistance = f(p, "opt.sim", Optimization.simDistance);
        Optimization.entityScale = f(p, "opt.entity", Optimization.entityScale);
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Modules.ALL) p.setProperty("module." + m.name, String.valueOf(m.enabled));
        p.setProperty("sky.aurora", String.valueOf(SkySettings.aurora));
        p.setProperty("sky.galaxy", String.valueOf(SkySettings.galaxy));
        p.setProperty("sky.shooting", String.valueOf(SkySettings.shootingStars));
        p.setProperty("sky.auroraIntensity", String.valueOf(SkySettings.auroraIntensity));
        p.setProperty("sky.galaxyBrightness", String.valueOf(SkySettings.galaxyBrightness));
        p.setProperty("sky.starRate", String.valueOf(SkySettings.starRate));
        p.setProperty("vm.x", String.valueOf(ViewModelSettings.x)); p.setProperty("vm.y", String.valueOf(ViewModelSettings.y));
        p.setProperty("vm.z", String.valueOf(ViewModelSettings.z)); p.setProperty("vm.scale", String.valueOf(ViewModelSettings.scale));
        p.setProperty("opt.particles", String.valueOf(Optimization.particles));
        p.setProperty("opt.clouds", String.valueOf(Optimization.clouds));
        p.setProperty("opt.shadows", String.valueOf(Optimization.shadows));
        p.setProperty("opt.fps", String.valueOf(Optimization.unlimitedFps));
        p.setProperty("opt.view", String.valueOf(Optimization.viewDistance));
        p.setProperty("opt.sim", String.valueOf(Optimization.simDistance));
        p.setProperty("opt.entity", String.valueOf(Optimization.entityScale));
        try (var out = Files.newOutputStream(file())) { p.store(out, "ReadVisual"); } catch (IOException ignored) {}
    }
}
