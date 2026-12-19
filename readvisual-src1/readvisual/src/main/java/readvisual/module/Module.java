package readvisual.module;

import net.minecraft.client.gui.screen.Screen;
import java.util.function.Function;

public class Module {
    public final String name;
    public final String icon;
    public boolean enabled;
    /** Создаёт экран настроек (ПКМ по плитке). null — настроек нет. */
    public Function<Screen, Screen> settings;

    public Module(String name, String icon) { this(name, icon, false); }
    public Module(String name, String icon, boolean enabled) { this.name = name; this.icon = icon; this.enabled = enabled; }

    public Module settings(Function<Screen, Screen> f) { this.settings = f; return this; }
    public void toggle() { enabled = !enabled; }
}
