package readvisual.module;

public class Module {
    public final String name;
    public final String icon;
    public boolean enabled;
    public Module(String name, String icon) { this.name = name; this.icon = icon; }
    public void toggle() { enabled = !enabled; }
}
