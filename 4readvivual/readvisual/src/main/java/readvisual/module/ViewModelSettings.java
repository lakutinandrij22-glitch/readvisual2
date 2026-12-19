package readvisual.module;

import net.minecraft.client.util.math.MatrixStack;

/** Положение руки (предмета в руке) от первого лица. */
public class ViewModelSettings {
    public static float x = 0f, y = 0f, z = 0f, scale = 1f;

    // запоминаем, что применили, чтобы точно откатить после отрисовки руки
    public static MatrixStack appliedTo;
    public static float ax, ay, az, as;

    public static void reset() { x = 0; y = 0; z = 0; scale = 1; }
}
