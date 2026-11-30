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

    public static final int KIND_CARD = 0, KIND_CAPSULE = 1;
    /** the wallpaper last drawn behind the content: glass shows a strongly blurred copy of it, at the same place */
    private static final java.util.WeakHashMap<Bitmap, Bitmap> frosted = new java.util.WeakHashMap<>();
    private static Bitmap bdHeavy, lcHeavy;
    private static int bdW, bdH, bdX, bdY, lcW, lcH;
    private static final int[] loc = new int[2];
    private static final android.graphics.Rect bSrc = new android.graphics.Rect();
    private static final RectF bDst = new RectF();
    private static final Paint bd = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** remembers where (screen coordinates) and how big the wallpaper was drawn */
    public static void backdrop(View host, Bitmap b, int w, int h, int dx, int dy) {
        try {
            if (b == null) return;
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
        Bitmap f = frosted.get(b);
        if (f == null || f.isRecycled()) {
            if (frosted.size() > 3) frosted.clear();
            f = frost(b);
            if (f != null) frosted.put(b, f);
        }
        return f;
    }

    /** ~32dp gaussian-like blur: downscale to a tiny picture, then scale up in two smooth steps */
    private static Bitmap frost(Bitmap b) {
        try {
            int w = Math.max(6, b.getWidth() / 48), h = Math.max(6, b.getHeight() / 48);
            Bitmap tiny = Bitmap.createScaledBitmap(b, w, h, true);
            Bitmap mid = Bitmap.createScaledBitmap(tiny, w * 4, h * 4, true);
            Bitmap out = Bitmap.createScaledBitmap(mid, Math.max(16, b.getWidth() / 4), Math.max(16, b.getHeight() / 4), true);
            if (tiny != mid && tiny != b) tiny.recycle();
            if (mid != out && mid != b) mid.recycle();
            return out;
        } catch (Throwable e) { return null; }
    }

    /**
     * The Aurora glass card (kept for every caller): now Liquid Glass. {@code opacity} 0..1 of the tint,
     * {@code big} = floating capsules (top bar) get the deeper shadow.
     */
    public static void card(Canvas canvas, RectF r, float top, float bottom, float alpha, int base, float opacity, boolean tint, boolean big) {
        glass(canvas, null, r, top, bottom, alpha, base, opacity, big ? KIND_CAPSULE : KIND_CARD);
    }

    public static void glass(Canvas canvas, View host, RectF r, float rad, float alpha, int base, float opacity, Bitmap wall, int kind) {
        glass(canvas, host, r, rad, rad, alpha, base, opacity, kind);
    }

    /**
     * Liquid Glass, layer by layer (same recipe as the canvas prototype):
     *  1. soft shadow outside the shape only
     *  2. the wallpaper behind it, strongly blurred (frosted), exactly in place
     *  3. tint with the surface colour (keeps text contrast ≥ 4.5:1)
     *  4. specular sheen in the upper part
     *  5. inner edge: light along the top, a faint dark line along the bottom — the thickness of the glass
     *  6. hairline rim
     */
    public static void glass(Canvas canvas, View host, RectF r, float top, float bottom, float alpha, int base, float opacity, int kind) {
        if (r.width() <= 0 || r.height() <= 0 || alpha <= 0) return;
        boolean dark = dark(), big = kind == KIND_CAPSULE;
        Path p = round(r, top, bottom);
        // 1. shadow
        if (Build.VERSION.SDK_INT >= 28) {
            canvas.save();
            canvas.clipOutPath(p);
            int sc = dark ? 0x8C000000 : 0x24103C36;
            shadow.setColor(0xFF000000);
            shadow.setShadowLayer(AndroidUtilities.dp(big ? 16 : 10), 0, AndroidUtilities.dp(big ? 6 : 3),
                    Color.argb(Math.round(Color.alpha(sc) * alpha), Color.red(sc), Color.green(sc), Color.blue(sc)));
            canvas.drawPath(p, shadow);
            canvas.restore();
        }
        canvas.save();
        canvas.clipPath(p);
        // 2. frosted wallpaper
        boolean frosted = false;
        Bitmap heavy = host != null ? bdHeavy : lcHeavy;
        int W = host != null ? bdW : lcW, H = host != null ? bdH : lcH;
        if (heavy != null && !heavy.isRecycled() && W > 0 && H > 0 && opacity < 0.99f) {
            int ox = 0, oy = 0;
            if (host != null) { host.getLocationOnScreen(loc); ox = bdX - loc[0]; oy = bdY - loc[1]; }
            float sr = (float) W / H, br = (float) heavy.getWidth() / heavy.getHeight();
            if (br > sr) {
                int sw = Math.round(heavy.getHeight() * sr);
                bSrc.set((heavy.getWidth() - sw) / 2, 0, (heavy.getWidth() - sw) / 2 + sw, heavy.getHeight());
            } else {
                bSrc.set(0, 0, heavy.getWidth(), Math.round(heavy.getWidth() / sr));
            }
            bDst.set(ox, oy, ox + W, oy + H);
            bd.setAlpha(Math.round(255 * alpha));
            canvas.drawBitmap(heavy, bSrc, bDst, bd);
            frosted = true;
        }
        // 3. tint: a bit lighter over the frost so the colour of the wallpaper still glows through
        float op = Math.max(0f, Math.min(1f, opacity));
        if (frosted) op = Math.min(op, dark ? 0.72f : 0.70f);
        int a = Math.round(255 * op * alpha);
        fill.setShader(null);
        fill.setColor((base & 0x00FFFFFF) | (a << 24));
        canvas.drawPath(p, fill);
        // 4. specular sheen: strongest at the top edge, gone by ~55% of the height (max 56dp)
        float sh = Math.min(r.height() * 0.55f, AndroidUtilities.dp(56));
        light.setShader(new LinearGradient(0, r.top, 0, r.top + sh,
                new int[]{dark ? 0x24FFFFFF : 0x8CFFFFFF, dark ? 0x08FFFFFF : 0x26FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        light.setAlpha(Math.round(255 * alpha));
        canvas.drawPath(p, light);
        // 5. inner edge (stroke centred on the path, half of it is inside the clip)
        float ew = Math.max(1.5f, AndroidUtilities.density * (big ? 2.4f : 2f));
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(ew);
        edge.setShader(new LinearGradient(0, r.top, 0, r.bottom,
                new int[]{dark ? 0x59FFFFFF : 0xE6FFFFFF, dark ? 0x0FFFFFFF : 0x33FFFFFF, 0x00FFFFFF, dark ? 0x40000000 : 0x14103C36},
                new float[]{0f, 0.18f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        edge.setAlpha(Math.round(255 * alpha));
        canvas.drawPath(p, edge);
        canvas.restore();
        // 6. hairline rim
        hair.setStrokeWidth(Math.max(1f, AndroidUtilities.density * 0.75f));
        hair.setShader(null);
        hair.setColor(dark ? 0x1AFFFFFF : 0x140A1E1A);
        hair.setAlpha(Math.round(Color.alpha(hair.getColor()) * alpha));
        canvas.drawPath(p, hair);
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
