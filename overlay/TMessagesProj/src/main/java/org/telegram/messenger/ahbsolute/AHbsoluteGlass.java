package org.telegram.messenger.ahbsolute;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Shader;
import android.os.SystemClock;

import org.telegram.messenger.AndroidUtilities;

/**
 * "Liquid Glass" message bubbles (patch group "msgglass", Theme's MessageDrawable):
 * the bubble body becomes translucent so the chat wallpaper shows through, then a bright specular highlight on the
 * upper part, a light rim and a soft darker lower edge give it the look of a drop of glass.
 */
public class AHbsoluteGlass {

    private static boolean cached;
    private static long cachedAt;
    private static final Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint low = new Paint(Paint.ANTI_ALIAS_FLAG);

    static {
        rim.setStyle(Paint.Style.STROKE);
        low.setStyle(Paint.Style.STROKE);
    }

    /** read at most twice a second: this runs for every bubble on every frame */
    public static boolean on() {
        long now = SystemClock.uptimeMillis();
        if (now - cachedAt > 500) {
            cachedAt = now;
            try {
                cached = AHbsoluteUi.ctx() != null && AHbsoluteUi.master(AHbsoluteUi.ctx()) && AHbsoluteUi.getBool("msgglass");
            } catch (Throwable e) {
                cached = false;
            }
        }
        return cached;
    }

    /** share of the bubble colour that stays */
    public static float bodyAlpha() {
        return Math.max(25, Math.min(95, AHbsoluteUi.getInt("msgglass_op", 62))) / 100f;
    }

    /** Design 2: your own messages stay a solid teal → indigo gradient (white text ≥ 4.5:1), the others are glass */
    public static float bodyAlpha(boolean out) {
        return out && AHbsoluteAurora.on() ? 1f : bodyAlpha();
    }

    private static int argb(float a, int rgb) { return (Math.round(255 * Math.max(0f, Math.min(1f, a))) << 24) | (rgb & 0x00FFFFFF); }

    /** Design 2 bubbles: the texture agent's sheen + inner edge (no rim outside the bubble) */
    private static void aurora(Canvas canvas, Path path, Rect b, boolean out) {
        boolean dark = AHbsoluteAurora.dark();
        float top = b.top, h = b.height();
        float gh = Math.min(h * 0.62f, AndroidUtilities.dp(120)) / 0.62f;
        if (out) shine.setShader(new LinearGradient(0, top, 0, top + gh, new int[]{argb(0.12f, 0xFFFFFF), argb(0.02f, 0xFFFFFF), 0x00FFFFFF}, new float[]{0f, 0.30f, 0.50f}, Shader.TileMode.CLAMP));
        else shine.setShader(new LinearGradient(0, top, 0, top + gh, new int[]{argb(dark ? 0.10f : 0.55f, 0xFFFFFF), argb(dark ? 0.025f : 0.12f, 0xFFFFFF), 0x00FFFFFF},
                new float[]{0f, 0.42f, 0.62f}, Shader.TileMode.CLAMP));
        canvas.drawPath(path, shine);
        canvas.save();
        canvas.clipPath(path);
        rim.setStrokeWidth(AndroidUtilities.dp(2)); // half of it is inside: a 1dp edge
        int[] cols = out ? new int[]{argb(0.45f, 0xFFFFFF), argb(0.08f, 0xFFFFFF), 0x00000000, argb(0.22f, 0x000000)}
                : dark ? new int[]{argb(0.22f, 0xFFFFFF), argb(0.04f, 0xFFFFFF), 0x00000000, argb(0.38f, 0x000000)}
                : new int[]{argb(0.95f, 0xFFFFFF), argb(0.35f, 0xFFFFFF), 0x00FFFFFF, argb(0.12f, 0x0F3C37)};
        rim.setShader(new LinearGradient(0, top, 0, top + h, cols, new float[]{0f, 0.35f, 0.70f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawPath(path, rim);
        rim.setShader(new LinearGradient(b.left, 0, b.left + AndroidUtilities.dp(60), 0, argb(out ? 0.18f : dark ? 0.10f : 0.50f, 0xFFFFFF), 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawPath(path, rim);
        canvas.restore();
    }

    public static void drawBubble(Canvas canvas, Path path, Rect b, boolean out) {
        try {
            if (b.height() <= 0) return;
            if (AHbsoluteAurora.on()) { aurora(canvas, path, b, out); return; }
            float top = b.top, h = b.height();
            // specular highlight: strong at the very top, gone by ~45% of the height
            shine.setShader(new LinearGradient(0, top, 0, top + Math.min(h, AndroidUtilities.dp(64)) * 0.9f,
                    new int[]{out ? 0x66FFFFFF : 0x80FFFFFF, 0x14FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawPath(path, shine);
            // light rim
            rim.setStrokeWidth(Math.max(1f, AndroidUtilities.density * 1.1f));
            if (out && AHbsoluteAurora.on()) {
                // Aurora: your own messages get the flowing teal → indigo rim
                // Aurora: the bubble itself is a teal → indigo gradient (theme), so a bright glassy rim reads best
                rim.setShader(new LinearGradient(0, top, 0, top + h, new int[]{0x99FFFFFF, 0x40FFFFFF, 0x26FFFFFF}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            } else {
                rim.setShader(new LinearGradient(0, top, 0, top + h, new int[]{0x99FFFFFF, 0x33FFFFFF, 0x1AFFFFFF}, new float[]{0f, 0.4f, 1f}, Shader.TileMode.CLAMP));
            }
            canvas.drawPath(path, rim);
            // soft darker lower edge (refraction)
            low.setStrokeWidth(Math.max(1f, AndroidUtilities.density * 2f));
            low.setShader(new LinearGradient(0, top + h * 0.6f, 0, top + h, 0x00000000, 0x1F000000, Shader.TileMode.CLAMP));
            canvas.save();
            canvas.clipPath(path);
            canvas.drawPath(path, low);
            canvas.restore();
        } catch (Throwable ignored) { }
    }
}
