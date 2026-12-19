package readvisual.sky;

import readvisual.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import org.joml.Matrix4f;

import java.util.List;

public class SkyRenderer {
    private static long last = System.nanoTime();

    /** Вызывается событием WorldRenderEvents.BEFORE_TRANSLUCENT каждый кадр. */
    public static void render(MatrixStack matrices, VertexConsumerProvider consumers) {
        if (!Modules.CUSTOM_SKY.enabled || matrices == null || consumers == null) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld world = mc.world;
        if (world == null || !world.getDimension().hasSkyLight()) return;

        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;

        float dayTime = world.getTimeOfDay() % 24000f;                  // 6000 = полдень, 18000 = полночь
        float dark = (1f - (float) Math.cos((dayTime - 6000f) / 24000f * Math.PI * 2)) / 2f;
        float night = Math.max(0f, Math.min(1f, (dark - 0.55f) / 0.3f));
        if (night <= 0.01f) return;

        List<SkyGeometry.Quad> quads = SkyGeometry.build(night, now / 1e9f, dt, dayTime / 24000f * (float) Math.PI * 2);
        if (quads.isEmpty()) return;

        // радиус неба: в пределах прорисовки, чтобы не перекрывать далёкую местность
        float radius = Math.max(96f, Math.min(380f, mc.options.getViewDistance().getValue() * 16f * 1.15f));
        float k = radius / 100f;

        VertexConsumer vc = consumers.getBuffer(RenderLayers.debugFilledBox());
        Matrix4f m = matrices.peek().getPositionMatrix();
        for (SkyGeometry.Quad q : quads) {
            float[] p = q.p();
            int c = q.argb();
            for (int i = 0; i < 4; i++) vc.vertex(m, p[i * 3] * k, p[i * 3 + 1] * k, p[i * 3 + 2] * k).color(c);
            for (int i = 3; i >= 0; i--) vc.vertex(m, p[i * 3] * k, p[i * 3 + 1] * k, p[i * 3 + 2] * k).color(c); // обратный обход, чтобы не зависеть от culling
        }
    }
}
