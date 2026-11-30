package org.telegram.messenger.ahbsolute;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

import static org.telegram.messenger.ahbsolute.AHbsolute.t;

/**
 * First visit to the AHbsolute settings: a friendly card on top that explains, step by step and in plain words,
 * where every group of settings lives. «Показать» scrolls to that section and lights it up, so even someone who
 * has never changed a setting in their life can follow it. It can be shown again from the bottom of the screen.
 */
public class AHbsoluteTutorial extends LinearLayout {

    private static SharedPreferences sp(Context c) { return c.getApplicationContext().getSharedPreferences("ahb_tutorial", Context.MODE_PRIVATE); }

    public static boolean shouldShow(Context c) { return c != null && !sp(c).getBoolean("done", false); }

    public static void setDone(Context c, boolean done) { sp(c).edit().putBoolean("done", done).apply(); }

    /** one step: emoji, title, text in plain words, the section title to show (null = nothing to show) */
    private static String[][] steps() {
        return new String[][]{
                {"👋", t("Добро пожаловать в AHbsolute!", "Welcome to AHbsolute!"),
                        t("Это страница настроек AHbsolute. Здесь меняется, как выглядит и работает приложение. Ничего не сломается: любую настройку можно вернуть обратно. Нажимайте «Далее» — я покажу, где что лежит.",
                                "This is the AHbsolute settings page. Here you change how the app looks and works. Nothing can break: every setting can be switched back. Tap «Next» and I will show you where everything is."),
                        null},
                {"🔍", t("Не нашли настройку? Поиск", "Can't find a setting? Search"),
                        t("Самое верхнее поле — поиск. Напишите туда одно слово, например «обои» или «аватар», и останутся только нужные пункты.",
                                "The very top field is search. Type one word, like «wallpaper» or «avatar», and only the matching items stay."),
                        "#search"},
                {"🎨", t("Дизайн — одной кнопкой", "Design — one switch"),
                        t("«Absolute Design 1» и «Absolute Design 2» меняют вид всего приложения сразу. Нажали — стало красиво. Нажали ещё раз — всё вернулось как было.",
                                "«Absolute Design 1» and «Absolute Design 2» change the look of the whole app at once. Tap — it looks new. Tap again — everything is back as it was."),
                        "#design"},
                {"🙂", t("Ваш профиль", "Your profile"),
                        t("Раздел «Профиль»: картинка за профилем (обои), стеклянные карточки, где стоит аватарка — слева, по центру или справа — и имя рядом с ней.",
                                "The «Profile» section: the picture behind your profile (wallpaper), glass cards, where your photo sits — left, centre or right — and the name next to it."),
                        t("Профиль", "Profile")},
                {"✨", t("Кастомизация", "Customization"),
                        t("Раздел «Кастомизация»: верхняя панель-капсула на главном экране. Здесь её размер, насколько скруглены углы и отступы от краёв.",
                                "The «Customization» section: the capsule top bar on the main screen. Its size, how round the corners are and the margins."),
                        t("Кастомизация", "Customization")},
                {"💬", t("Чаты и сообщения", "Chats and messages"),
                        t("«Главный экран» — карточки чатов, расстояние между ними, обои за списком. «Сообщения» — стеклянные пузыри, счётчик букв, «Экстремальное удаление» и падающие буквы.",
                                "«Main screen» — chat cards, the space between them, wallpaper behind the list. «Messages» — glass bubbles, letter counter, «Extreme deletion» and falling letters."),
                        t("Главный экран", "Main screen")},
                {"🖼", t("Баннер и репосты", "Banner and reposts"),
                        t("«Баннер профиля» — своя картинка над аватаркой. «Репосты» — то, чем вы поделились, видно в отдельной вкладке профиля.",
                                "«Profile banner» — your own picture above your photo. «Reposts» — what you shared shows in its own profile tab."),
                        t("Баннер профиля", "Profile banner")},
                {"🔒", t("Приватность и перенос", "Privacy and transfer"),
                        t("«Приватность» — скрыть текст сообщений в списке и запретить скриншоты. «Перенос настроек» — код из цифр: скопировали на одном телефоне, ввели на другом — всё как у вас.",
                                "«Privacy» — hide message text in the list and block screenshots. «Settings transfer» — a number code: copy it on one phone, enter it on another — everything is like yours."),
                        t("Приватность", "Privacy")},
                {"✅", t("Готово!", "All set!"),
                        t("Вы знаете, где всё лежит. Эта подсказка больше не появится сама — открыть её снова можно в самом низу страницы: «Показать обучение».",
                                "You know where everything is. This guide won't pop up by itself again — open it any time at the very bottom: «Show the guide»."),
                        null},
        };
    }

    private final String[][] steps = steps();
    private final LinearLayout list;
    private final Runnable onClose;
    private int step;
    private final TextView emoji, counter, title, text, back, next, show;
    private final LinearLayout dots;
    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accent = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();

    private static int dp(float v) { return AndroidUtilities.dp(v); }

    public AHbsoluteTutorial(Context c, LinearLayout list, Runnable onClose) {
        super(c);
        this.list = list;
        this.onClose = onClose;
        setOrientation(VERTICAL);
        setWillNotDraw(false);
        setPadding(dp(18), dp(16), dp(18), dp(14));
        int textColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        int gray = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText);

        LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = new TextView(c);
        badge.setText(t("ПОДСКАЗКА", "GUIDE"));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(AndroidUtilities.bold());
        badge.setLetterSpacing(0.08f);
        badge.setTextColor(0xFFFFFFFF);
        badge.setPadding(dp(9), dp(3), dp(9), dp(3));
        GradientDrawable bd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xFF14B8A6, 0xFF6366F1});
        bd.setCornerRadius(dp(10));
        badge.setBackground(bd);
        top.addView(badge);
        counter = new TextView(c);
        counter.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        counter.setTextColor(gray);
        counter.setPadding(dp(10), 0, 0, 0);
        top.addView(counter, new LayoutParams(0, -2, 1f));
        TextView close = new TextView(c);
        close.setText("✕");
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        close.setTextColor(gray);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription(t("Закрыть подсказку", "Close the guide"));
        close.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_listSelector), 1));
        close.setOnClickListener(v -> finish());
        top.addView(close, new LayoutParams(dp(36), dp(36)));
        addView(top);

        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.TOP);
        row.setPadding(0, dp(10), 0, 0);
        emoji = new TextView(c);
        emoji.setTextSize(TypedValue.COMPLEX_UNIT_SP, 34);
        emoji.setGravity(Gravity.CENTER);
        row.addView(emoji, new LayoutParams(dp(56), dp(56)));
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(VERTICAL);
        col.setPadding(dp(12), 0, 0, 0);
        title = new TextView(c);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(textColor);
        col.addView(title);
        text = new TextView(c);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        text.setLineSpacing(dp(3), 1f);
        text.setTextColor(textColor);
        text.setAlpha(0.86f);
        text.setPadding(0, dp(6), 0, 0);
        col.addView(text);
        row.addView(col, new LayoutParams(0, -2, 1f));
        addView(row);

        dots = new LinearLayout(c);
        dots.setGravity(Gravity.CENTER);
        dots.setPadding(0, dp(14), 0, dp(10));
        for (int i = 0; i < steps.length; i++) dots.addView(new View(c), new LayoutParams(dp(6), dp(6)));
        addView(dots);

        LinearLayout buttons = new LinearLayout(c);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        back = button(c, t("Назад", "Back"), false);
        back.setOnClickListener(v -> go(step - 1));
        buttons.addView(back, new LayoutParams(-2, dp(44)));
        show = button(c, t("Показать", "Show me"), false);
        show.setOnClickListener(v -> reveal(steps[step][3]));
        LayoutParams sl = new LayoutParams(-2, dp(44));
        sl.leftMargin = dp(8);
        buttons.addView(show, sl);
        buttons.addView(new View(c), new LayoutParams(0, 1, 1f));
        next = button(c, "", true);
        next.setOnClickListener(v -> { if (step >= steps.length - 1) finish(); else go(step + 1); });
        buttons.addView(next, new LayoutParams(-2, dp(44)));
        addView(buttons);
        go(0);
    }

    private static TextView button(Context c, String s, boolean primary) {
        TextView b = new TextView(c);
        b.setText(s);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        b.setTypeface(AndroidUtilities.bold());
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(18), 0, dp(18), 0);
        b.setMinWidth(dp(96));
        GradientDrawable d;
        if (primary) {
            d = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xFF0D9488, 0xFF4F46E5});
            b.setTextColor(0xFFFFFFFF);
        } else {
            d = new GradientDrawable();
            d.setColor(0x1A14B8A6);
            b.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));
        }
        d.setCornerRadius(dp(22));
        b.setBackground(d);
        return b;
    }

    private void go(int s) {
        step = Math.max(0, Math.min(steps.length - 1, s));
        String[] st = steps[step];
        emoji.setText(st[0]);
        title.setText(st[1]);
        text.setText(st[2]);
        counter.setText(t("Шаг ", "Step ") + (step + 1) + t(" из ", " of ") + steps.length);
        back.setVisibility(step == 0 ? GONE : VISIBLE);
        show.setVisibility(st[3] == null ? GONE : VISIBLE);
        next.setText(step == steps.length - 1 ? t("Понятно", "Got it") : t("Далее", "Next"));
        for (int i = 0; i < dots.getChildCount(); i++) {
            View d = dots.getChildAt(i);
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(3));
            g.setColor(i == step ? 0xFF14B8A6 : 0x4D8A9A98);
            d.setBackground(g);
            LayoutParams lp = (LayoutParams) d.getLayoutParams();
            lp.width = dp(i == step ? 18 : 6);
            lp.leftMargin = lp.rightMargin = dp(3);
            d.setLayoutParams(lp);
        }
        // a short cross-fade so the change of text is noticed
        title.setAlpha(0f);
        title.animate().alpha(1f).setDuration(220).start();
        text.setAlpha(0f);
        text.animate().alpha(0.86f).setDuration(260).start();
    }

    private void finish() {
        setDone(getContext(), true);
        animate().alpha(0f).translationY(-dp(12)).setDuration(220).withEndAction(() -> {
            setVisibility(GONE);
            if (onClose != null) onClose.run();
        }).start();
    }

    /** scrolls to the section (its title text, or #search / #design) and lights it up for a moment */
    private void reveal(String key) {
        if (key == null) return;
        View target = null;
        for (int i = 0; i < list.getChildCount() && target == null; i++) {
            View v = list.getChildAt(i);
            if (v == this || v.getVisibility() != VISIBLE) continue;
            Object tag = v.getTag(TAG_KEY);
            if (key.equals(tag)) target = v;
            else if (!key.startsWith("#") && key.equals(textOf(v))) target = v;
        }
        if (target == null) return;
        ScrollView sv = null;
        for (ViewParent p = list.getParent(); p != null; p = p.getParent()) if (p instanceof ScrollView) { sv = (ScrollView) p; break; }
        if (sv != null) {
            int y = target.getTop();
            for (ViewParent p = list; p != null && p != sv && p instanceof View; p = p.getParent()) y += ((View) p).getTop();
            sv.smoothScrollTo(0, Math.max(0, y - dp(16)));
        }
        flash(target);
    }

    static final int TAG_KEY = 0x7A0B1C04;

    /** marks a row the tutorial can point at */
    public static void mark(View v, String key) { if (v != null) v.setTag(TAG_KEY, key); }

    private static String textOf(View v) {
        try {
            if (v instanceof org.telegram.ui.Cells.HeaderCell) return String.valueOf(((org.telegram.ui.Cells.HeaderCell) v).getTextView().getText());
            if (v instanceof TextView) return String.valueOf(((TextView) v).getText());
        } catch (Throwable ignored) { }
        return null;
    }

    private static void flash(final View v) {
        if (android.os.Build.VERSION.SDK_INT < 23) return; // View foreground: Android 6+
        final android.graphics.drawable.Drawable old = v.getForeground();
        final GradientDrawable glow = new GradientDrawable();
        glow.setCornerRadius(dp(14));
        glow.setColor(0x3314B8A6);
        glow.setStroke(dp(2), 0xFF14B8A6);
        v.setForeground(glow);
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f, 1f, 0f);
        a.setDuration(2200);
        a.setStartDelay(250);
        a.addUpdateListener(an -> { glow.setAlpha(Math.round(255 * (float) an.getAnimatedValue())); v.invalidate(); });
        a.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) { v.setForeground(old); }
        });
        glow.setAlpha(0);
        a.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        r.set(0, 0, getWidth(), getHeight());
        float rad = dp(20);
        int base = Theme.getColor(Theme.key_windowBackgroundWhite);
        if (AHbsoluteAurora.on()) {
            AHbsoluteAurora.glass(canvas, this, r, rad, rad, 1f, base, 0.8f, AHbsoluteAurora.KIND_CAPSULE);
        } else {
            bg.setColor(base);
            bg.setShadowLayer(dp(8), 0, dp(2), 0x26000000);
            canvas.drawRoundRect(r, rad, rad, bg);
        }
        // a thin teal → indigo line on top: «this is something new»
        accent.setShader(new LinearGradient(0, 0, getWidth(), 0, 0xFF14B8A6, 0xFF6366F1, Shader.TileMode.CLAMP));
        canvas.save();
        canvas.clipRect(0, 0, getWidth(), dp(3));
        canvas.drawRoundRect(r, rad, rad, accent);
        canvas.restore();
        super.onDraw(canvas);
    }
}
