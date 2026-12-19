package readvisual.gui;

import readvisual.module.ViewModelSettings;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;

public class ViewModelScreen extends GenericSettingsScreen {
    public ViewModelScreen(Screen parent) {
        super(parent, "VIEW MODEL", List.<Object>of(
                new Label("В чате: тяните руку ЛКМ, колёсико с ЛКМ — размер"),
                new Slider("Влево / вправо", -1f, 1f, () -> ViewModelSettings.x, v -> ViewModelSettings.x = v),
                new Slider("Вниз / вверх", -1f, 1f, () -> ViewModelSettings.y, v -> ViewModelSettings.y = v),
                new Slider("Ближе / дальше", -1f, 1f, () -> ViewModelSettings.z, v -> ViewModelSettings.z = v),
                new Slider("Размер", 0.3f, 2f, () -> ViewModelSettings.scale, v -> ViewModelSettings.scale = v),
                new Button("Сбросить положение", ViewModelSettings::reset)));
    }
}
