package readvisual.gui;

import readvisual.module.Optimization;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;

public class OptimizationScreen extends GenericSettingsScreen {
    public OptimizationScreen(Screen parent) {
        super(parent, "OPTIMIZATION", List.<Object>of(
                new Label("Меняет настройки игры, при выключении всё вернётся"),
                new Toggle("Минимум частиц", () -> Optimization.particles, v -> Optimization.particles = v),
                new Toggle("Без облаков", () -> Optimization.clouds, v -> Optimization.clouds = v),
                new Toggle("Без теней сущностей", () -> Optimization.shadows, v -> Optimization.shadows = v),
                new Toggle("Без лимита FPS", () -> Optimization.unlimitedFps, v -> Optimization.unlimitedFps = v),
                new Slider("Дальность прорисовки", 2f, 16f, () -> Optimization.viewDistance, v -> Optimization.viewDistance = v),
                new Slider("Дальность симуляции", 5f, 12f, () -> Optimization.simDistance, v -> Optimization.simDistance = v),
                new Slider("Дальность мобов (блоки)", 8f, 128f, () -> Optimization.entityRange, v -> Optimization.entityRange = v),
                new Label("128 = без ограничения, игроки видны всегда")));
    }
}
