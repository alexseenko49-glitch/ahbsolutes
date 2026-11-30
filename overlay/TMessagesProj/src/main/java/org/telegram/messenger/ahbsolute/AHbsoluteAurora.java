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

    /**
     * The Aurora glass card. {@code opacity} 0..1 of the frosted fill, {@code tint} = unread / highlighted,
     * {@code big} = floating elements (capsule bar) get a deeper shadow.
     */
    public static void card(Canvas canvas, RectF r, float top, float bottom, float alpha, int base, float opacity, boolean tint, boolean big) {
        if (r.width() <= 0 || r.height() <= 0 || alpha <= 0) return;
        boolean dark = dark();
        Path p = round(r, top, bottom);
        // 1. soft shadow, outside the card only (so the frosted fill stays clean)
        if (Build.VERSION.SDK_INT >= 28) {
            canvas.save();
            canvas.clipOutPath(p);
            // the shape itself is clipped away, only its shadow layer stays (hardware-accelerated since Android 9)
            int sc = dark ? 0x73000000 : 0x29105A50;
            shadow.setColor(0xFF000000);
            shadow.setShadowLayer(AndroidUtilities.dp(big ? 13 : 9), 0, AndroidUtilities.dp(big ? 7 : 4),
                    Color.argb(Math.round(Color.alpha(sc) * alpha), Color.red(sc), Color.green(sc), Color.blue(sc)));
            canvas.drawPath(p, shadow);
            canvas.restore();
        }
        // 2. frosted fill (+ teal tint)
        int a = Math.round(255 * Math.max(0f, Math.min(1f, opacity)) * alpha);
        fill.setShader(null);
        fill.setColor((base & 0x00FFFFFF) | (a << 24));
        canvas.drawPath(p, fill);
        if (tint) {
            fill.setColor(dark ? 0x122DD4BF : 0x0F0FB5A4);
            canvas.drawPath(p, fill);
        }
        // 2b. frosted texture + fine grain (assets from the texture pass)
        AHbsoluteTextures.overGlass(canvas, p, alpha * Math.min(1f, 0.35f + opacity), dark);
        // 3. light from the top
        float lh = Math.min(r.height(), AndroidUtilities.dp(90));
        light.setShader(new LinearGradient(0, r.top, 0, r.top + lh, dark ? 0x17FFFFFF : 0x8CFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        light.setAlpha(Math.round(255 * alpha));
        canvas.drawPath(p, light);
        // 4. hairline rim
        hair.setStrokeWidth(Math.max(1f, AndroidUtilities.density * 0.75f));
        hair.setColor(dark ? 0x14FFFFFF : 0xBFFFFFFF);
        hair.setAlpha(Math.round(Color.alpha(hair.getColor()) * alpha));
        canvas.drawPath(p, hair);
        // 5. specular aurora arc: bright in the top-left corner, gone by the middle
        spec.setStrokeWidth(AndroidUtilities.dp(1.3f));
        spec.setShader(new LinearGradient(r.left, r.top, r.left + r.width() * 0.55f, r.top + r.height() * 0.9f,
                new int[]{dark ? 0xD95EEAD4 : 0xB314B8A6, dark ? 0x40818CF8 : 0x33818CF8, 0x00818CF8}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        spec.setAlpha(Math.round(255 * alpha));
        canvas.drawPath(p, spec);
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
        boolean dark = dark();
        tab.setShader(new LinearGradient(tmp.left, 0, tmp.right, 0, new int[]{TEAL, CYAN, INDIGO}, null, Shader.TileMode.CLAMP));
        tab.setAlpha(dark ? 70 : 52);
        tab.setShadowLayer(AndroidUtilities.dp(8), 0, 0, dark ? 0x552DD4BF : 0x332DD4BF);
        canvas.drawRoundRect(tmp, r, r, tab);
        tab.clearShadowLayer();
        tabRim.setStyle(Paint.Style.STROKE);
        tabRim.setStrokeWidth(Math.max(1f, AndroidUtilities.dp(1)));
        tabRim.setShader(new LinearGradient(tmp.left, tmp.top, tmp.right, tmp.bottom, dark ? 0x995EEAD4 : 0x8014B8A6, dark ? 0x40818CF8 : 0x33818CF8, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(tmp, r, r, tabRim);
        return true;
    }

    private static final java.util.WeakHashMap<Paint, Boolean> counted = new java.util.WeakHashMap<>();

    /** DialogCell unread counter: aurora gradient fill while drawing (the shared paint is restored right after) */
    public static void counterOn(Paint p, RectF r) {
        try {
            if (!on() || p != Theme.dialogs_countPaint) return;
            p.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom, TEAL, INDIGO, Shader.TileMode.CLAMP));
            counted.put(p, Boolean.TRUE);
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
        float t = phase(26000) * (float) Math.PI * 2f;
        float s = 1.10f + 0.03f * (float) Math.sin(t * 2f);
        float dx = (float) Math.sin(t) * w * 0.035f, dy = (float) Math.cos(t * 0.75f) * h * 0.02f;
        canvas.save();
        canvas.translate(w / 2f + dx, h / 2f + dy);
        canvas.scale(s, s);
        canvas.translate(-w / 2f, -h / 2f);
        AHbsoluteProfile.drawCover(canvas, b, w, h);
        canvas.restore();
        vignette(canvas, w, h);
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
        if (v != null && on()) v.postInvalidateDelayed(40);
    }
}
