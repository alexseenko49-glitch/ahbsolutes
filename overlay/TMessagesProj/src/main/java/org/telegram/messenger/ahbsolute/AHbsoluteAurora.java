package org.telegram.messenger.ahbsolute;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

/**
 * Absolute Design 2 «Aurora» — the interface elements (prototyped on canvas first, then ported 1:1):
 *  - glass card: soft shadow outside only, frosted fill, light from the top, hairline rim and a teal specular arc that
 *    catches the light in the top-left corner and fades out by the middle (no gaudy full-colour borders)
 *  - unread chats: faint teal tint, a glowing aurora pill on the left and a slowly turning aurora ring around the avatar
 *  - read chats: a quiet hairline ring around the avatar
 *  - living wallpaper: northern lights drift and breathe, with a depth vignette at the top and the bottom
 */
public class AHbsoluteAurora {

    static final int TEAL = 0xFF14B8A6, CYAN = 0xFF22D3EE, INDIGO = 0xFF818CF8;
    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint hair = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint spec = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint pill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint vignette = new Paint();
    private static final Path path = new Path();
    private static final float[] radii = new float[8];
    private static final RectF tmp = new RectF();
    private static final Matrix m = new Matrix();
    private static boolean cachedOn, cachedDark;
    private static long cachedAt;
    private static int vigH = -1;
    private static boolean vigDark;

    static {
        hair.setStyle(Paint.Style.STROKE);
        spec.setStyle(Paint.Style.STROKE);
        ring.setStyle(Paint.Style.STROKE);
    }

    /** Design 2 is active (read at most twice a second — called while drawing) */
    public static boolean on() {
        refresh();
        return cachedOn;
    }

    static boolean dark() {
        refresh();
        return cachedDark;
    }

    private static void refresh() {
        long now = SystemClock.uptimeMillis();
        if (now - cachedAt > 500) {
            cachedAt = now;
            try { cachedOn = AHbsoluteUi.ctx() != null && AHbsoluteUi.master(AHbsoluteUi.ctx()) && AHbsoluteDesign.variant(AHbsoluteUi.ctx()) == 2; }
            catch (Throwable e) { cachedOn = false; }
            try {
                int c = Theme.getColor(Theme.key_windowBackgroundWhite);
                cachedDark = (Color.red(c) * 299 + Color.green(c) * 587 + Color.blue(c) * 114) / 1000 < 110;
            } catch (Throwable e) { cachedDark = true; }
        }
    }

    public static boolean living() { return on() && AHbsoluteUi.getBool("livewall"); }

    private static float phase(long period) { return (SystemClock.uptimeMillis() % period) / (float) period; }

    private static Path round(RectF r, float top, float bottom) {
        path.rewind();
        radii[0] = radii[1] = radii[2] = radii[3] = top;
        radii[4] = radii[5] = radii[6] = radii[7] = bottom;
        path.addRoundRect(r, radii, Path.Direction.CW);
        return path;
    }

    /* ------------------------------------------------------------ Liquid Glass ------------------------------------------------------------ */

    public static final int KIND_CARD = 0, KIND_CAPSULE = 1, KIND_SECTION = 2;
    /** the wallpaper last drawn behind the content: glass shows a strongly blurred, richer copy of it, at the same place */
    private static final java.util.WeakHashMap<Bitmap, Bitmap> frosted = new java.util.WeakHashMap<>();
    private static boolean frostedDark;
    private static Bitmap bdHeavy, lcHeavy;
    private static int bdW, bdH, bdX, bdY, lcW, lcH;
    private static final int[] loc = new int[2];
    private static final Matrix bm = new Matrix();
    private static final Paint bd = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final Path inner = new Path();
    private static final RectF in = new RectF();

    static {
        fill.setDither(true);
        light.setDither(true);
        edge.setStyle(Paint.Style.STROKE);
    }

    /** remembers where (screen coordinates) and how big the wallpaper was drawn */
    public static void backdrop(View host, Bitmap b, int w, int h, int dx, int dy) {
        try {
            if (b == null || !on()) return;
            bdHeavy = heavy(b);
            bdW = w; bdH = h;
            if (host != null) { host.getLocationOnScreen(loc); bdX = loc[0] + dx; bdY = loc[1] + dy; }
        } catch (Throwable ignored) { }
    }

    /** the wallpaper was just drawn at (0, 0, w, h) of the canvas that the next glass shapes (without a host view) use */
    public static void local(Bitmap b, int w, int h) {
        if (b == null || !on()) return;
        lcHeavy = heavy(b);
        lcW = w; lcH = h;
    }

    private static Bitmap heavy(Bitmap b) {
        boolean dark = dark();
        if (dark != frostedDark) { frosted.clear(); frostedDark = dark; }
        Bitmap f = frosted.get(b);
        if (f == null || f.isRecycled()) {
            if (frosted.size() > 3) frosted.clear();
            f = frost(b, dark);
            if (f != null) frosted.put(b, f);
        }
        return f;
    }

    /** ≈ 32dp blur (tiny picture scaled up in smooth steps) with the saturation lifted: 1.35 at night, 1.25 by day */
    private static Bitmap frost(Bitmap b, boolean dark) {
        try {
            int w = Math.max(6, b.getWidth() / 40), h = Math.max(6, b.getHeight() / 40);
            Bitmap tiny = Bitmap.createScaledBitmap(b, w, h, true);
            Bitmap mid = Bitmap.createScaledBitmap(tiny, w * 4, h * 4, true);
            int ow = Math.max(16, b.getWidth() / 4), oh = Math.max(16, b.getHeight() / 4);
            Bitmap out = Bitmap.createBitmap(ow, oh, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
            android.graphics.ColorMatrix cm = new android.graphics.ColorMatrix();
            cm.setSaturation(dark ? 1.35f : 1.25f);
            p.setColorFilter(new android.graphics.ColorMatrixColorFilter(cm));
            c.drawBitmap(mid, null, new RectF(0, 0, ow, oh), p);
            if (tiny != b) tiny.recycle();
            if (mid != b) mid.recycle();
            return out;
        } catch (Throwable e) { return null; }
    }

    /** the Aurora glass card (kept for every caller): Liquid Glass; {@code big} = floating capsules */
    public static void card(Canvas canvas, RectF r, float top, float bottom, float alpha, int base, float opacity, boolean tint, boolean big) {
        glass(canvas, null, r, top, bottom, alpha, base, opacity, big ? KIND_CAPSULE : KIND_SECTION);
    }

    public static void glass(Canvas canvas, View host, RectF r, float rad, float alpha, int base, float opacity, Bitmap wall, int kind) {
        glass(canvas, host, r, rad, rad, alpha, base, opacity, kind);
    }

    private static int argb(float a, int rgb) { return (Math.round(255 * Math.max(0f, Math.min(1f, a))) << 24) | (rgb & 0x00FFFFFF); }

    /**
     * Liquid Glass, layer by layer (the texture agent's recipe, checked for WCAG contrast in both themes):
     *  e. soft shadow outside the shape only
     *  a. the frosted wallpaper behind it, in place, magnified 1.035× like a lens
     *  b. tint with the surface colour (card .50/.62, capsule .60/.70, section .56/.66; +.12 without wallpaper)
     *  c. specular sheen from the top (ends ≤ 120dp)
     *  d. inner edge: light along the top, dark along the bottom, plus a light pass from the left
     *  f. very quiet cyan → indigo refraction along the rim
     */
    public static void glass(Canvas canvas, View host, RectF r, float top, float bottom, float alpha, int base, float opacity, int kind) {
        if (r.width() <= 0 || r.height() <= 0 || alpha <= 0) return;
        boolean dark = dark(), big = kind == KIND_CAPSULE;
        Path p = round(r, top, bottom);
        // e. shadow
        if (Build.VERSION.SDK_INT >= 28) {
            canvas.save();
            canvas.clipOutPath(p);
            shadow.setColor(0xFF000000);
            if (dark) shadow.setShadowLayer(AndroidUtilities.dp(18) / 2f, 0, AndroidUtilities.dp(6), argb(0.42f * alpha, 0x000000));
            else shadow.setShadowLayer(AndroidUtilities.dp(22) / 2f, 0, AndroidUtilities.dp(8), argb(0.10f * alpha, 0x103C38));
            canvas.drawPath(p, shadow);
            canvas.restore();
        }
        // a. frosted wallpaper through a BitmapShader: anti-aliased round edges, no clipPath steps
        Bitmap heavy = host != null ? bdHeavy : lcHeavy;
        int W = host != null ? bdW : lcW, H = host != null ? bdH : lcH;
        boolean wall = heavy != null && !heavy.isRecycled() && W > 0 && H > 0 && opacity < 0.99f;
        if (wall) {
            int ox = 0, oy = 0;
            if (host != null) { host.getLocationOnScreen(loc); ox = bdX - loc[0]; oy = bdY - loc[1]; }
            // same cover crop as the screen wallpaper
            float sr = (float) W / H, br = (float) heavy.getWidth() / heavy.getHeight();
            float sx, sy, tx, ty;
            if (br > sr) { float sw = heavy.getHeight() * sr; sx = W / sw; sy = (float) H / heavy.getHeight(); tx = -(heavy.getWidth() - sw) / 2f * sx; ty = 0; }
            else { float sh = heavy.getWidth() / sr; sx = (float) W / heavy.getWidth(); sy = H / sh; tx = 0; ty = 0; }
            bm.setScale(sx, sy);
            bm.postTranslate(tx + ox, ty + oy);
            bm.postScale(1.035f, 1.035f, r.centerX(), r.centerY());
            android.graphics.BitmapShader bs = new android.graphics.BitmapShader(heavy, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            bs.setLocalMatrix(bm);
            bd.setShader(bs);
            bd.setAlpha(Math.round(255 * alpha));
            canvas.drawPath(p, bd);
            bd.setShader(null);
        } else {
            fill.setShader(null);
            fill.setColor(argb(alpha, dark ? 0x06100F : 0xEEF4F2));
            canvas.drawPath(p, fill);
        }
        // b. tint
        float t = dark ? (kind == KIND_CARD ? 0.50f : big ? 0.60f : 0.56f) : (kind == KIND_CARD ? 0.62f : big ? 0.70f : 0.66f);
        if (wall) t += Math.max(-0.12f, Math.min(0.25f, opacity - 0.64f)); // the «glass opacity» setting still moves it a little
        else t += 0.12f;
        fill.setShader(null);
        fill.setColor(argb(t * alpha, dark ? 0x131D1C : 0xFFFFFF));
        canvas.drawPath(p, fill);
        // c. specular sheen
        float gh = Math.min(r.height() * 0.62f, AndroidUtilities.dp(120)) / 0.62f;
        light.setShader(new LinearGradient(0, r.top, 0, r.top + gh,
                new int[]{argb((dark ? 0.10f : 0.55f) * alpha, 0xFFFFFF), argb((dark ? 0.025f : 0.12f) * alpha, 0xFFFFFF), 0x00FFFFFF},
                new float[]{0f, dark ? 0.42f : 0.40f, 0.62f}, Shader.TileMode.CLAMP));
        canvas.drawPath(p, light);
        // d. inner edge: a 1dp line just inside the shape
        float hw = AndroidUtilities.dp(1) / 2f;
        in.set(r.left + hw, r.top + hw, r.right - hw, r.bottom - hw);
        inner.rewind();
        radii[0] = radii[1] = radii[2] = radii[3] = Math.max(0, top - hw);
        radii[4] = radii[5] = radii[6] = radii[7] = Math.max(0, bottom - hw);
        inner.addRoundRect(in, radii, Path.Direction.CW);
        edge.setStrokeWidth(AndroidUtilities.dp(1));
        edge.setShader(new LinearGradient(0, r.top, 0, r.bottom,
                dark ? new int[]{argb(0.22f * alpha, 0xFFFFFF), argb(0.04f * alpha, 0xFFFFFF), 0x00000000, argb(0.38f * alpha, 0x000000)}
                     : new int[]{argb(0.95f * alpha, 0xFFFFFF), argb(0.35f * alpha, 0xFFFFFF), 0x00FFFFFF, argb(0.12f * alpha, 0x0F3C37)},
                new float[]{0f, 0.35f, 0.70f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawPath(inner, edge);
        edge.setShader(new LinearGradient(r.left, 0, r.left + AndroidUtilities.dp(60), 0,
                argb((dark ? 0.10f : 0.50f) * alpha, 0xFFFFFF), 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawPath(inner, edge);
        // f. refraction: 1.5dp, cyan → clear → indigo along the diagonal
        float rw = AndroidUtilities.dp(1.5f);
        in.set(r.left + rw / 2f, r.top + rw / 2f, r.right - rw / 2f, r.bottom - rw / 2f);
        inner.rewind();
        radii[0] = radii[1] = radii[2] = radii[3] = Math.max(0, top - rw / 2f);
        radii[4] = radii[5] = radii[6] = radii[7] = Math.max(0, bottom - rw / 2f);
        inner.addRoundRect(in, radii, Path.Direction.CW);
        edge.setStrokeWidth(rw);
        edge.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom,
                dark ? new int[]{argb(0.16f * alpha, 0x22D3EE), 0x0022D3EE, argb(0.16f * alpha, 0x818CF8)}
                     : new int[]{argb(0.20f * alpha, 0x14B8A6), 0x0014B8A6, argb(0.18f * alpha, 0x6366F1)},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawPath(inner, edge);
        edge.setShader(null);
    }

    /** glowing aurora pill on the left of an unread chat card */
    public static void unreadPill(Canvas canvas, RectF card, float alpha) {
        float h = card.height();
        tmp.set(card.left + AndroidUtilities.dp(4), card.top + h * 0.28f, card.left + AndroidUtilities.dp(7.5f), card.bottom - h * 0.28f);
        pill.setShader(new LinearGradient(0, tmp.top, 0, tmp.bottom, TEAL, INDIGO, Shader.TileMode.CLAMP));
        pill.setAlpha(Math.round(255 * alpha));
        float pulse = 0.75f + 0.25f * (float) Math.sin(phase(2600) * Math.PI * 2);
        pill.setShadowLayer(AndroidUtilities.dp(6) * pulse, 0, 0, Color.argb(Math.round(200 * alpha), 45, 212, 191));
        canvas.drawRoundRect(tmp, AndroidUtilities.dp(2), AndroidUtilities.dp(2), pill);
        pill.clearShadowLayer();
    }

    /** ring around an avatar: turning aurora for unread chats, quiet hairline otherwise */
    public static void avatarRing(Canvas canvas, float cx, float cy, float radius, boolean active, float alpha) {
        float r = radius + AndroidUtilities.dp(3.5f);
        if (active) {
            float pulse = 0.8f + 0.2f * (float) Math.sin(phase(3000) * Math.PI * 2);
            AHbsoluteTextures.glow(canvas, cx, cy, radius * 1.9f * pulse, alpha * 0.8f, dark());
            ring.setStrokeWidth(AndroidUtilities.dp(2.2f));
            SweepGradient sg = new SweepGradient(cx, cy, new int[]{TEAL, CYAN, INDIGO, TEAL}, null);
            m.setRotate(phase(5200) * 360f, cx, cy);
            sg.setLocalMatrix(m);
            ring.setShader(sg);
            ring.setAlpha(Math.round(255 * alpha));
            ring.setShadowLayer(AndroidUtilities.dp(5), 0, 0, Color.argb(Math.round(150 * alpha), 45, 212, 191));
        } else {
            ring.setStrokeWidth(Math.max(1f, AndroidUtilities.dp(1.1f)));
            ring.setShader(null);
            ring.setColor(dark() ? 0x29FFFFFF : 0x1A0E1A17);
            ring.setAlpha(Math.round(Color.alpha(ring.getColor()) * alpha));
            ring.clearShadowLayer();
        }
        canvas.drawCircle(cx, cy, r, ring);
        ring.clearShadowLayer();
    }

    private static final Paint tab = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint tabRim = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** FilterTabsView: the selected folder becomes a glowing aurora pill (false = Telegram draws its own) */
    public static boolean tabPill(Canvas canvas, android.graphics.Rect b) {
        if (!on() || b == null || b.width() <= 0) return false;
        tmp.set(b);
        float r = tmp.height() / 2f;
        tab.setShader(null);
        tab.setColor(dark() ? 0x1F2DD4BF : 0x1A0D9488);
        canvas.drawRoundRect(tmp, r, r, tab);
        return true;
    }

    private static final java.util.WeakHashMap<Paint, Boolean> counted = new java.util.WeakHashMap<>();

    /** DialogCell unread counter: aurora gradient fill while drawing (the shared paint is restored right after) */
    public static void counterOn(Paint p, RectF r) {
        try {
            // professional look: solid accent counters straight from the palette; nothing to change here
            if (p == null || r == null) return;
        } catch (Throwable ignored) { }
    }

    public static void counterOff(Paint p) {
        if (p != null && counted.remove(p) != null) p.setShader(null);
    }

    /** kept for callers of the first Aurora version: now the refined specular rim */
    public static void drawEdge(Canvas canvas, RectF r, float topRadius, float bottomRadius, float alpha, boolean strong) {
        Path p = round(r, topRadius, bottomRadius);
        spec.setStrokeWidth(AndroidUtilities.dp(strong ? 1.8f : 1.3f));
        spec.setShader(new LinearGradient(r.left, r.top, r.left + r.width() * 0.55f, r.top + r.height() * 0.9f,
                new int[]{0xD95EEAD4, 0x40818CF8, 0x00818CF8}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        spec.setAlpha(Math.round(255 * alpha));
        canvas.drawPath(p, spec);
    }

    /** the living wallpaper: slow drift and breathing scale + depth vignette; same geometry everywhere so screens line up */
    public static void drawLiving(Canvas canvas, Bitmap b, int w, int h) {
        float t = phase(48000) * (float) Math.PI * 2f;
        float s = 1.06f + 0.015f * (float) Math.sin(t * 2f);
        float dx = (float) Math.sin(t) * w * 0.018f, dy = (float) Math.cos(t * 0.75f) * h * 0.01f;
        canvas.save();
        canvas.translate(w / 2f + dx, h / 2f + dy);
        canvas.scale(s, s);
        canvas.translate(-w / 2f, -h / 2f);
        AHbsoluteProfile.drawCover(canvas, b, w, h);
        canvas.restore();
        veil(canvas, w, h);
    }

    /** the wallpaper is a quiet backdrop: a page-coloured veil keeps it from competing with the content */
    public static void veil(Canvas canvas, int w, int h) {
        vignette.setShader(null);
        vignette.setColor(dark() ? 0x8C06100F : 0x59EEF4F2);
        canvas.drawRect(0, 0, w, h, vignette);
    }

    /** depth: darker (night) / lighter (day) at the very top and bottom */
    public static void vignette(Canvas canvas, int w, int h) {
        boolean dark = dark();
        if (vigH != h || vigDark != dark) {
            int edge = dark ? 0x66000000 : 0x47FFFFFF, edge2 = dark ? 0x73000000 : 0x59FFFFFF;
            vignette.setShader(new LinearGradient(0, 0, 0, h, new int[]{edge, 0, 0, edge2}, new float[]{0f, 0.22f, 0.78f, 1f}, Shader.TileMode.CLAMP));
            vigH = h;
            vigDark = dark;
        }
        canvas.drawRect(0, 0, w, h, vignette);
    }

    /** keeps a living wallpaper / turning rings moving (~25 fps, only in Design 2) */
    public static void tick(View v) {
        if (v != null && living()) v.postInvalidateDelayed(40);
    }
}
