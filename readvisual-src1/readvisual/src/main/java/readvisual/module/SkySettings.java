package readvisual.module;

/** Настройки Custom Sky (открываются по ПКМ на плитке). */
public class SkySettings {
    public static boolean aurora = true;
    public static boolean galaxy = true;
    public static boolean shootingStars = true;

    public static float auroraIntensity = 0.7f;   // 0..1
    public static float galaxyBrightness = 0.6f;  // 0..1
    public static float starRate = 0.4f;          // 0..1 частота звездопада
}
