package readvisual.mixin;

import readvisual.module.Modules;
import readvisual.module.Optimization;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
public class EntityRenderManagerMixin {
    // x, y, z — позиция камеры. Далёкие мобы и предметы не рисуются (хитбокс и логика остаются). Игроков не трогаем.
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void readvisual$range(Entity entity, Frustum frustum, double x, double y, double z,
                                  CallbackInfoReturnable<Boolean> cir) {
        if (!Modules.OPTIMIZATION.enabled || Optimization.entityRange >= 128f) return;
        if (entity instanceof PlayerEntity) return;
        double dx = entity.getX() - x, dy = entity.getY() - y, dz = entity.getZ() - z;
        double r = Optimization.entityRange;
        if (dx * dx + dy * dy + dz * dz > r * r) cir.setReturnValue(false);
    }
}
