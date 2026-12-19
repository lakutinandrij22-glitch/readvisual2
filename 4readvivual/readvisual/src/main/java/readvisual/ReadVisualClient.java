package readvisual;

import readvisual.gui.ClickGuiScreen;
import readvisual.gui.ReadVisualMenuScreen;
import readvisual.module.Modules;
import readvisual.module.Optimization;
import readvisual.module.ViewModelSettings;
import readvisual.sky.SkyRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ReadVisualClient implements ClientModInitializer {
    private static KeyBinding openGui;

    private static boolean leftMouseHeld() {
        return GLFW.glfwGetMouseButton(MinecraftClient.getInstance().getWindow().getHandle(),
                GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
    }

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

            // Запасной путь: после выхода из мира игра может открыть ванильное меню в обход setScreen
            if (Modules.MAIN_MENU.enabled && mc.currentScreen != null
                    && mc.currentScreen.getClass() == TitleScreen.class) {
                mc.setScreen(new ReadVisualMenuScreen());
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            Optimization.restore(mc);
            Config.save();
        });

        // Custom Sky рисуется после непрозрачной геометрии мира
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(ctx -> SkyRenderer.render(ctx.matrices(), ctx.consumers()));

        // View Model: в чате руку тянут ЛКМ, колёсико при зажатой ЛКМ меняет размер (вперёд — меньше, назад — больше)
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof ChatScreen)) return;

            ScreenMouseEvents.beforeMouseDrag(screen).register((s, ctx, dx, dy) -> {
                if (Modules.VIEW_MODEL.enabled) {
                    ViewModelSettings.x += (float) dx * 0.003f;
                    ViewModelSettings.y -= (float) dy * 0.003f;
                }
            });

            ScreenMouseEvents.allowMouseScroll(screen).register((s, mx, my, hAmount, vAmount) -> {
                if (Modules.VIEW_MODEL.enabled && leftMouseHeld()) {
                    ViewModelSettings.scale = Math.max(0.3f, Math.min(2f, ViewModelSettings.scale - (float) vAmount * 0.05f));
                    return false; // не прокручивать чат
                }
                return true;
            });

            ScreenEvents.afterRender(screen).register((s, g, mx, my, td) -> {
                if (Modules.VIEW_MODEL.enabled)
                    g.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                            "View Model: тяните руку ЛКМ, колёсико — размер", 6, 6, 0xFF3DDC6B);
            });
        });
    }
}
