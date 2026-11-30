package org.telegram.messenger.ahbsolute;

import android.content.Context;
import android.graphics.Typeface;

import org.telegram.messenger.ApplicationLoader;

/**
 * Design 2 typography: Telegram's medium / extra-bold typeface (titles, names, buttons, counters) becomes Inter
 * (OFL, assets/fonts). Read synchronously from the preferences because Telegram asks for the font very early;
 * Telegram caches typefaces, so a change applies after the app restarts.
 */
public class AHbsoluteFonts {

    private static Boolean active;
    private static Typeface semi, heavy;

    private static boolean active() {
        if (active == null) {
            boolean a = false;
            try {
                Context c = ApplicationLoader.applicationContext;
                if (c != null) {
                    boolean master = c.getSharedPreferences("ahb_ui", Context.MODE_PRIVATE).getBoolean("master", true);
                    boolean font = c.getSharedPreferences("ahb_ui", Context.MODE_PRIVATE).getBoolean("d2font", true);
                    int dv = c.getSharedPreferences("ahb_design", Context.MODE_PRIVATE).getInt("dv", -1);
                    a = master && font && dv == 2;
                }
            } catch (Throwable ignored) { }
            active = a;
        }
        return active;
    }

    private static Typeface load(String name) {
        try { return Typeface.createFromAsset(ApplicationLoader.applicationContext.getAssets(), "fonts/" + name); } catch (Throwable e) { return null; }
    }

    /** AndroidUtilities.bold(): Inter SemiBold in Design 2, null = Telegram's own */
    public static Typeface bold() {
        if (!active()) return null;
        if (semi == null) semi = load("ahb_inter_semibold.otf");
        return semi;
    }

    /** AndroidUtilities.getTypeface(path): medium → Inter SemiBold, extra bold → Inter Bold */
    public static Typeface forAsset(String path) {
        if (path == null || !active()) return null;
        if (path.endsWith("rmedium.ttf")) return bold();
        if (path.endsWith("rextrabold.ttf") || path.endsWith("rbold.ttf")) {
            if (heavy == null) heavy = load("ahb_inter_bold.otf");
            return heavy;
        }
        return null;
    }
}
