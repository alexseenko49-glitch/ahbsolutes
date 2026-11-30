package org.telegram.messenger.ahbsolute;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Iterator;

import static org.telegram.messenger.ahbsolute.AHbsolute.t;

/**
 * "Absolute Design 1": one switch that turns the whole client into the AHbsolute design while keeping every
 * Telegram and AHbsolute function where it is:
 *  - Absolute Design 1 theme (light or night, follows the current Telegram theme) with its own wallpaper
 *  - glass profile: the design wallpaper behind the profile, frosted translucent cards, banner on top
 *  - glass bottom panel, compact rounded top bar, chat opening animation
 * Everything it changes is remembered and restored when the switch is turned off.
 */
public class AHbsoluteDesign {

    private static final String[] UI_KEYS = {"master", "glass", "topbar", "anim", "wp", "msgglass", "chatcards", "mainwall", "textfall", "livewall"};
    private static final String[][] STR_KEYS = {
            {"banner", AHbsoluteBanner.OFF}, {"banner_pos", "50"}, {"banner_fade", "40"}, {"banner_dim", "15"}, {"banner_op", "100"},
            {"prof_wp", AHbsoluteBanner.OFF}, {"prof_glass", "0"}, {"prof_glass_op", "62"}, {"prof_wp_blur", "1"}, {"prof_wp_dim", "0"},
            {"chat_gap", "0"}, {"chat_radius", "18"}, {"msgglass_op", "62"},
            {"bar_size", "92"}, {"bar_radius", "24"}, {"bar_margin", "10"}, {"prof_av_pos", "0"}, {"prof_name_align", "3"},
    };

    private static SharedPreferences sp(Context c) { return c.getApplicationContext().getSharedPreferences("ahb_design", Context.MODE_PRIVATE); }

    public static boolean isOn(Context c) { return variant(c) != 0; }

    /** 0 = off, 1 = Absolute Design 1, 2 = Absolute Design 2 «Aurora» */
    public static int variant(Context c) {
        if (c == null) return 0;
        SharedPreferences p = sp(c);
        int v = p.getInt("dv", -1);
        if (v < 0) v = p.getBoolean("d1", false) ? 1 : 0;
        return v;
    }

    public static String title() { return "Absolute Design 1"; }
    public static String title2() { return "Absolute Design 2"; }

    public static String subtitle2() {
        return t("Design 2 «Aurora» — Liquid Glass везде: каждый чат — отдельная стеклянная карточка, сквозь которую мягко видны обои, стеклянные капсула-панель, профиль, настройки и пузыри сообщений, бирюзово-индиговые ваши сообщения, шрифт Inter, аватар слева с именем рядом.",
                "Design 2 «Aurora» — Liquid Glass everywhere: every chat is its own glass card with the wallpaper softly showing through, glass capsule bar, profile, settings and message bubbles, teal → indigo own messages, Inter font, avatar on the left with the name beside it.");
    }

    /** switches between off / Design 1 / Design 2 (the previous design is undone first) */
    public static String setVariant(Context c, int v) {
        int cur = variant(c);
        if (cur == v) return null;
        String err = null;
        if (cur != 0) err = setOnInternal(c, false, cur);
        if (v != 0) err = setOnInternal(c, true, v);
        return err;
    }

    public static String subtitle() {
        return t("Новый интерфейс AHbsolute: чаты-карточки из стекла поверх фирменных обоев, градиентный заголовок, сообщения Liquid Glass, стеклянный профиль и плавные анимации. Все функции Telegram и AHbsolute на месте.",
                "The new AHbsolute interface: glass chat cards over the signature wallpaper, gradient title, Liquid Glass messages, glass profile and smooth animations. Every Telegram and AHbsolute feature stays.");
    }

    /** returns null on success, otherwise an error text */
    public static String setOn(Context c, boolean on) { return setVariant(c, on ? 1 : 0); }

    private static String setOnInternal(Context c, boolean on, int v) {
        String err = null;
        try {
            if (on) {
                // remember everything we are about to change
                JSONObject b = new JSONObject();
                for (String k : UI_KEYS) b.put("b_" + k, AHbsoluteUi.getBool(k));
                for (String[] kv : STR_KEYS) b.put("s_" + kv[0], AHbsoluteUi.getStr(kv[0], kv[1]));
                b.put("theme", AHbsoluteThemes.selectedId(c));
                sp(c).edit().putString("backup", b.toString()).putBoolean("d1", v == 1).putInt("dv", v).apply();

                for (String k : UI_KEYS) if (!AHbsoluteUi.getBool(k)) AHbsoluteUi.toggle(c, k);
                boolean night = false;
                try { night = org.telegram.ui.ActionBar.Theme.isCurrentThemeDark(); } catch (Throwable ignored) { }
                String base = v == 2 ? "design2" : "design1";
                int idx = AHbsoluteThemes.indexOf(night ? base + "n" : base);
                if (idx >= 0) err = AHbsoluteThemes.apply(c, idx);
                // glass profile over the design wallpaper; the banner shows the top of the same picture,
                // so header and page read as one continuous image
                AHbsoluteUi.putStr("prof_wp", AHbsoluteBanner.THEME);
                AHbsoluteUi.putStr("prof_glass", "1");
                AHbsoluteUi.putStr("prof_glass_op", night ? "55" : "62");
                AHbsoluteUi.putStr("prof_wp_blur", "1");
                AHbsoluteUi.putStr("banner", AHbsoluteBanner.THEME);
                AHbsoluteUi.putStr("banner_pos", "0");
                AHbsoluteUi.putStr("banner_fade", "0");
                AHbsoluteUi.putStr("banner_dim", night ? "10" : "0");
                AHbsoluteUi.putStr("banner_op", "100");
                // main screen: floating glass chat cards over the design wallpaper, a little air between them
                AHbsoluteUi.putStr("chat_gap", "6");
                AHbsoluteUi.putStr("chat_radius", "20");
                AHbsoluteUi.putStr("msgglass_op", night ? "58" : "66");
                if (v == 2) {
                    // Aurora: roomier, rounder, avatar on the left with the name next to it
                    AHbsoluteUi.putStr("chat_gap", "8");
                    AHbsoluteUi.putStr("chat_radius", "24");
                    AHbsoluteUi.putStr("bar_size", "88");
                    AHbsoluteUi.putStr("bar_radius", "99");
                    AHbsoluteUi.putStr("bar_margin", "14");
                    AHbsoluteUi.putStr("prof_av_pos", "1");
                    AHbsoluteUi.putStr("prof_name_align", "4");
                    AHbsoluteUi.putStr("prof_wp_blur", "2");
                    AHbsoluteUi.putStr("chat_radius", "22");
                    AHbsoluteUi.putStr("bar_radius", "99");
                    // Liquid Glass everywhere: cards, capsule, profile, settings and the message bubbles
                    if (!AHbsoluteUi.getBool("msgglass")) AHbsoluteUi.toggle(c, "msgglass");
                    AHbsoluteUi.putStr("msgglass_op", night ? "70" : "74");
                    AHbsoluteUi.putStr("prof_glass_op", night ? "62" : "66");
                    AHbsoluteUi.putStr("chat_gap", "8");
                    if (AHbsoluteUi.getBool("livewall")) AHbsoluteUi.toggle(c, "livewall");
                    if (!AHbsoluteUi.getBool("textfall")) AHbsoluteUi.toggle(c, "textfall");
                }
            } else {
                JSONObject b = new JSONObject(sp(c).getString("backup", "{}"));
                Iterator<String> it = b.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    if (k.startsWith("b_")) {
                        String key = k.substring(2);
                        if (AHbsoluteUi.getBool(key) != b.getBoolean(k)) AHbsoluteUi.toggle(c, key);
                    } else if (k.startsWith("s_")) {
                        AHbsoluteUi.putStr(k.substring(2), b.getString(k));
                    }
                }
                String prev = b.optString("theme", "");
                int idx = AHbsoluteThemes.indexOf(prev);
                err = idx >= 0 ? AHbsoluteThemes.apply(c, idx) : AHbsoluteThemes.reset(c);
                sp(c).edit().putBoolean("d1", false).putInt("dv", 0).remove("backup").apply();
            }
        } catch (Throwable e) {
            err = String.valueOf(e);
        }
        AHbsoluteBanner.invalidate();
        AHbsoluteProfile.invalidate();
        AHbsoluteUi.diag("d_design", "design " + v + (on ? " on" : " off") + (err == null ? ", ok" : ", " + err));
        AHbsoluteShare.publishSoon();
        return err;
    }
}
