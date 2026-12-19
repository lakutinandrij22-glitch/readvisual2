package readvisual.mixin;

import readvisual.gui.ReadVisualMenuScreen;
import readvisual.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    // Подменяем ванильное главное меню нашим.
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen readvisual$menu(Screen screen) {
        if (Modules.MAIN_MENU.enabled && screen != null && screen.getClass() == TitleScreen.class) {
            return new ReadVisualMenuScreen();
        }
        return screen;
    }
}
