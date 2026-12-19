package readvisual;

import readvisual.gui.ClickGuiScreen;
import readvisual.module.Modules;
import readvisual.module.Optimization;
import readvisual.module.ViewModelSettings;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ReadVisualClient implements ClientModInitializer {
    private static KeyBinding openGui;

    @Override
    public void onInitializeClient() {
        Config.load();

        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.readvisual.open_gui", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGui.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ClickGuiScreen());
            }
            Optimization.tick(mc);
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            Optimization.restore(mc);
            Config.save();
        });

        // View Model: в открытом чате руку можно тянуть мышью (если модуль включён)
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof ChatScreen) {
                ScreenMouseEvents.beforeMouseDrag(screen).register((s, ctx, dx, dy) -> {
                    if (Modules.VIEW_MODEL.enabled) {
                        ViewModelSettings.x += (float) dx * 0.003f;
                        ViewModelSettings.y -= (float) dy * 0.003f;
                    }
                });
                ScreenEvents.afterRender(screen).register((s, g, mx, my, td) -> {
                    if (Modules.VIEW_MODEL.enabled)
                        g.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                                "View Model: тяните руку мышью", 6, 6, 0xFF3DDC6B);
                });
            }
        });
    }
}
