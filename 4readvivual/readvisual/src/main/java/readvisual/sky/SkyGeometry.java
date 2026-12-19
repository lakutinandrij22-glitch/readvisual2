package readvisual.sky;

import readvisual.module.SkySettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Вся математика неба (сияние, галактика, звездопад) без привязки к рендер-API:
 * на выходе список цветных четырёхугольников в мировых координатах относительно камеры.
 */
public class SkyGeometry {
    public record Quad(float[] p, int argb) {} // p = 12 floats: 4 вершины по xyz

    private static final float R = 100f;
    private static final Random RNG = new Random(1337);
    private static final List<float[]> GALAXY = new ArrayList<>(); // x,y,z,size,r,g,b
    private static final List<float[]> METEORS = new ArrayList<>(); // dir(3), vel(3), life, maxLife

    static {
        // Галактика: полоса вдоль наклонённого большого круга
        for (int i = 0; i < 2500; i++) {
            double a = RNG.nextDouble() * Math.PI * 2;
            double spread = RNG.nextGaussian() * 0.12;
            double x = Math.cos(a), y = spread, z = Math.sin(a);
            double tilt = 0.6; // наклон полосы
            double ty = y * Math.cos(tilt) - z * Math.sin(tilt);
            double tz = y * Math.sin(tilt) + z * Math.cos(tilt);
            double len = Math.sqrt(x * x + ty * ty + tz * tz);
            float t = RNG.nextFloat();
            GALAXY.add(new float[]{(float) (x / len), (float) (ty / len), (float) (tz / len),
                    0.25f + RNG.nextFloat() * 0.7f, 0.55f + 0.4f * t, 0.45f + 0.2f * (1 - t), 0.9f});
        }
    }

    public static List<Quad> build(float night, float timeSeconds, float dt, float dayAngle) {
        List<Quad> out = new ArrayList<>();
        if (night <= 0.01f) return out;
        if (SkySettings.galaxy) galaxy(out, night, dayAngle);
        if (SkySettings.aurora) aurora(out, night, timeSeconds);
        if (SkySettings.shootingStars) meteors(out, night, dt);
        return out;
    }

    private static void galaxy(List<Quad> out, float night, float dayAngle) {
        float cs = (float) Math.cos(dayAngle), sn = (float) Math.sin(dayAngle);
        float b = SkySettings.galaxyBrightness * night;
        for (float[] s : GALAXY) {
            int a = (int) (Math.min(1f, b * 0.8f) * 255);
            int col = (a << 24) | ((int) (s[4] * 255) << 16) | ((int) (s[5] * 255) << 8) | (int) (s[6] * 255);
            float ry = s[1] * cs - s[2] * sn, rz = s[1] * sn + s[2] * cs; // поворот вокруг оси восток-запад
            out.add(billboard(s[0], ry, rz, s[3] * 0.5f, col));
        }
    }

    private static void aurora(List<Quad> out, float night, float t) {
        int segs = 64;
        float intensity = SkySettings.auroraIntensity * night;
        for (int i = 0; i < segs; i++) {
            float u0 = i / (float) segs, u1 = (i + 1) / (float) segs;
            // дуга на севере: углы от -70° до +70° вокруг направления на север (-Z)
            double a0 = Math.toRadians(-70 + 140 * u0), a1 = Math.toRadians(-70 + 140 * u1);
            for (int layer = 0; layer < 6; layer++) {
                float e0 = 0.12f + layer * 0.07f, e1 = e0 + 0.07f;
                float wave0 = (float) Math.sin(t * 0.6 + u0 * 9 + layer * 0.4) * 0.05f;
                float wave1 = (float) Math.sin(t * 0.6 + u1 * 9 + layer * 0.4) * 0.05f;
                float fade = (float) (Math.sin(Math.PI * u0) * (0.6 + 0.4 * Math.sin(t * 0.9 + u0 * 5)));
                float alpha = Math.max(0, intensity * fade * (1f - layer / 7f)) * 0.55f;
                float k = layer / 5f; // зелёный -> фиолетовый
                int col = ((int) (alpha * 255) << 24) | ((int) (60 + 120 * k) << 16)
                        | ((int) (255 - 120 * k) << 8) | (int) (120 + 110 * k);
                float[] p = new float[12];
                put(p, 0, a0, e0 + wave0); put(p, 3, a1, e0 + wave1);
                put(p, 6, a1, e1 + wave1); put(p, 9, a0, e1 + wave0);
                out.add(new Quad(p, col));
            }
        }
    }

    private static void put(float[] p, int i, double az, double el) {
        p[i] = (float) (Math.sin(az) * Math.cos(el)) * R;
        p[i + 1] = (float) Math.sin(el * 2.2) * R * 0.9f;
        p[i + 2] = (float) (-Math.cos(az) * Math.cos(el)) * R;
    }

    private static void meteors(List<Quad> out, float night, float dt) {
        if (RNG.nextFloat() < SkySettings.starRate * 0.03f * dt * 20 && METEORS.size() < 8) {
            double az = RNG.nextDouble() * Math.PI * 2, el = 0.5 + RNG.nextDouble() * 0.8;
            float x = (float) (Math.cos(az) * Math.cos(el)), y = (float) Math.sin(el), z = (float) (Math.sin(az) * Math.cos(el));
            METEORS.add(new float[]{x, y, z, 0.6f * (RNG.nextBoolean() ? 1 : -1), -0.35f, 0.5f, 0f, 1.2f});
        }
        METEORS.removeIf(m -> m[6] >= m[7]);
        for (float[] m : METEORS) {
            m[6] += dt;
            m[0] += m[3] * dt; m[1] += m[4] * dt; m[2] += m[5] * dt;
            float life = 1f - m[6] / m[7];
            for (int tr = 0; tr < 10; tr++) { // хвост
                float f = tr * 0.04f;
                float len = (float) Math.sqrt(m[0] * m[0] + m[1] * m[1] + m[2] * m[2]);
                float x = (m[0] - m[3] * f) / len, y = (m[1] - m[4] * f) / len, z = (m[2] - m[5] * f) / len;
                int a = (int) (Math.max(0, life * (1f - tr / 10f)) * night * 255);
                out.add(billboard(x, y, z, 0.9f - tr * 0.07f, (a << 24) | 0xFFFFFF));
            }
        }
    }

    /** Маленький квадрат, лежащий на сфере в направлении (x,y,z). */
    private static Quad billboard(float x, float y, float z, float size, int argb) {
        float len = (float) Math.sqrt(x * x + y * y + z * z);
        x /= len; y /= len; z /= len;
        float rx = -z, ry = 0, rz = x; // right = up × dir
        float rl = (float) Math.sqrt(rx * rx + rz * rz); if (rl < 1e-4f) { rx = 1; rz = 0; rl = 1; }
        rx /= rl; rz /= rl;
        float ux = y * rz, uy = z * rx - x * rz, uz = -y * rx; // up = dir × right
        float s = size * 0.5f;
        float cx = x * R, cy = y * R, cz = z * R;
        return new Quad(new float[]{
                cx - rx * s - ux * s, cy - ry * s - uy * s, cz - rz * s - uz * s,
                cx + rx * s - ux * s, cy + ry * s - uy * s, cz + rz * s - uz * s,
                cx + rx * s + ux * s, cy + ry * s + uy * s, cz + rz * s + uz * s,
                cx - rx * s + ux * s, cy - ry * s + uy * s, cz - rz * s + uz * s}, argb);
    }
}
