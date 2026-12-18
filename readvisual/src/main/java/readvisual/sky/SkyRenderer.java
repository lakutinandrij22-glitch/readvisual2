package readvisual.sky;

import readvisual.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import org.joml.Matrix4f;

import java.util.List;

public class SkyRenderer {
    private static long last = System.nanoTime();

    /** Вызывается из миксина каждый кадр после отрисовки мира. */
    public static void render(Matrix4f viewRotation, float tickDelta) {
        if (!Modules.CUSTOM_SKY.enabled) return;
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world == null || !world.getDimension().hasSkyLight()) return;

        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;

        float angle = world.getSkyAngle(tickDelta);                 // 0 = полдень, 0.5 = полночь
        float dark = (1f - (float) Math.cos(angle * Math.PI * 2)) / 2f;
        float night = Math.max(0f, Math.min(1f, (dark - 0.55f) / 0.3f));

        List<SkyGeometry.Quad> quads = SkyGeometry.build(night, now / 1e9f, dt);
        if (quads.isEmpty()) return;
        SkyDraw.draw(quads, viewRotation);
    }
}
