package org.telegram.messenger.ahbsolute;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.io.InputStream;

/**
 * Design 2 assets: tileable grain and frost textures laid over glass (assets/ahb_themes/aurora_*.png) and the Inter
 * typeface (assets/fonts/ahb_inter_*.otf, OFL). Everything is loaded lazily once; a missing file simply means "no texture".
 */
public class AHbsoluteTextures {

    private static Paint grain, frost;
    private static Bitmap glow;
    private static final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final android.graphics.RectF glowDst = new android.graphics.RectF();
    private static boolean tried;
    private static Typeface semibold, bold;
    private static boolean triedFont;

    private static Bitmap load(Context c, String name) {
        try (InputStream in = c.getAssets().open("ahb_themes/" + name)) {
            return BitmapFactory.decodeStream(in);
        } catch (Throwable e) {
            return null;
        }
    }

    private static Paint tile(Bitmap b) {
        if (b == null) return null;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        p.setShader(new BitmapShader(b, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        return p;
    }

    private static void init() {
        if (tried) return;
        tried = true;
        Context c = AHbsoluteUi.ctx();
        if (c == null) { tried = false; return; }
        grain = tile(load(c, "aurora_grain.png"));
        frost = tile(load(c, "aurora_frost.png"));
        glow = load(c, "aurora_glow.png");
    }

    /** frost + grain over a glass shape; strength 0..1 */
    public static void overGlass(Canvas canvas, Path shape, float alpha, boolean dark) {
        try {
            init();
            if (frost != null) {
                frost.setAlpha(Math.round((dark ? 120 : 170) * alpha));
                canvas.drawPath(shape, frost);
            }
            if (grain != null) {
                grain.setAlpha(Math.round((dark ? 255 : 200) * alpha));
                canvas.drawPath(shape, grain);
            }
        } catch (Throwable ignored) { }
    }

    /** soft aurora halo (night: additive light, day: gentle tint) centred at cx, cy */
    public static void glow(Canvas canvas, float cx, float cy, float radius, float alpha, boolean dark) {
        try {
            init();
            if (glow == null) return;
            glowDst.set(cx - radius, cy - radius, cx + radius, cy + radius);
            glowPaint.setAlpha(Math.round((dark ? 170 : 70) * alpha));
            glowPaint.setXfermode(dark ? new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.ADD) : null);
            canvas.drawBitmap(glow, null, glowDst, glowPaint);
        } catch (Throwable ignored) { }
    }

    /** Inter SemiBold / Bold for Design 2 titles (null when the font cannot be read) */
    public static Typeface font(boolean heavy) {
        if (!triedFont) {
            triedFont = true;
            Context c = AHbsoluteUi.ctx();
            try { if (c != null) semibold = Typeface.createFromAsset(c.getAssets(), "fonts/ahb_inter_semibold.otf"); } catch (Throwable ignored) { }
            try { if (c != null) bold = Typeface.createFromAsset(c.getAssets(), "fonts/ahb_inter_bold.otf"); } catch (Throwable ignored) { }
            if (c == null) triedFont = false;
        }
        return heavy && bold != null ? bold : semibold;
    }
}
