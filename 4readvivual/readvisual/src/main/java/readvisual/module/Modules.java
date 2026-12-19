package readvisual.module;

import readvisual.gui.OptimizationScreen;
import readvisual.gui.SkySettingsScreen;
import readvisual.gui.ViewModelScreen;

import java.util.List;

public class Modules {
    public static final Module CUSTOM_SKY = new Module("Custom Sky", "S").settings(SkySettingsScreen::new);
    public static final Module VIEW_MODEL = new Module("View Model", "V").settings(ViewModelScreen::new);
    public static final Module OPTIMIZATION = new Module("Optimization", "O").settings(OptimizationScreen::new);
    public static final Module MAIN_MENU = new Module("Main Menu", "M", true);
    public static final List<Module> ALL = List.of(CUSTOM_SKY, VIEW_MODEL, OPTIMIZATION, MAIN_MENU);
}
