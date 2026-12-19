package readvisual.mixin;

import readvisual.module.Modules;
import readvisual.module.ViewModelSettings;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    // Единственный аргумент типа MatrixStack — подменяем его с применённым смещением руки.
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true)
    private MatrixStack readvisual$shift(MatrixStack matrices) {
        if (Modules.VIEW_MODEL.enabled) {
            ViewModelSettings.ax = ViewModelSettings.x;
            ViewModelSettings.ay = ViewModelSettings.y;
            ViewModelSettings.az = ViewModelSettings.z;
            ViewModelSettings.as = ViewModelSettings.scale;
            matrices.translate(ViewModelSettings.ax, ViewModelSettings.ay, ViewModelSettings.az);
            matrices.scale(ViewModelSettings.as, ViewModelSettings.as, ViewModelSettings.as);
            ViewModelSettings.appliedTo = matrices;
        }
        return matrices;
    }

    // После отрисовки откатываем смещение, чтобы оно не накапливалось на второй руке.
    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void readvisual$unshift(CallbackInfo ci) {
        MatrixStack m = ViewModelSettings.appliedTo;
        if (m != null) {
            float s = ViewModelSettings.as == 0 ? 1f : 1f / ViewModelSettings.as;
            m.scale(s, s, s);
            m.translate(-ViewModelSettings.ax, -ViewModelSettings.ay, -ViewModelSettings.az);
            ViewModelSettings.appliedTo = null;
        }
    }
}
