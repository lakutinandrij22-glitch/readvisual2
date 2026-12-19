package readvisual.sky;

import org.joml.Matrix4f;
import java.util.List;

/**
 * ТОЛЬКО ЭТОТ КЛАСС зависит от рендер-API Minecraft 1.21.11
 * (после переписывания рендера в 1.21.5–1.21.9 он изменился: RenderPipeline, GpuBuffer, RenderPass).
 *
 * Нужно: вывести quads как цветные полупрозрачные четырёхугольники (формат POSITION_COLOR,
 * аддитивное смешивание, без depth write), применив viewRotation (без трансляции камеры).
 * Подставьте здесь вызов под актуальный API — подсказка: смотрите, как ванильный SkyRendering
 * рисует звёзды (renderStars) в 1.21.11, и повторите тот же приём с RenderPipelines.POSITION_COLOR.
 */
public class SkyDraw {
    public static void draw(List<SkyGeometry.Quad> quads, Matrix4f viewRotation) {
        // TODO(1.21.11): отрисовка quads
    }
}
