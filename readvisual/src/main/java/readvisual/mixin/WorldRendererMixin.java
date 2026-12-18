package readvisual.mixin;

import readvisual.sky.SkyRenderer;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
    // Матчится по имени; если в 1.21.11 методов render несколько — укажите полную сигнатуру.
    @Inject(method = "render", at = @At("TAIL"))
    private void readvisual$sky(CallbackInfo ci) {
        SkyRenderer.render(new Matrix4f(), 0f);
    }
}
