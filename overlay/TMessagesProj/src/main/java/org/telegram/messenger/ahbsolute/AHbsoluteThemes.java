package org.telegram.messenger.ahbsolute;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.telegram.messenger.ahbsolute.AHbsolute.t;

/**
 * AHbsolute custom Telegram themes (they replace the light / dark theme).
 * A theme = generated .attheme file (colors + wallpaper from assets/ahb_themes/*.jpg) applied through
 * Telegram's own Theme class. Every call into Telegram's Theme class goes through reflection, so a change in
 * Telegram's internal API can never break the build: it only makes the apply step show an error message.
 */
public class AHbsoluteThemes {

    private static final String[] IDS = {"vice", "chess", "absolut", "teg", "design1", "design1n", "design2", "design2n"};
    private static final String[] NAMES = {"Vice", "Chess", "Absolut", "Teg", "Absolute Design 1", "Absolute Design 1 Night", "Absolute Design 2", "Absolute Design 2 Night"};
    // dark, bg, bgGray, text, hint, accent, bar, bubbleIn, bubbleOut, textOut, link
    private static final long[][] P = {
        // vice: deep blue -> magenta
        {1, 0xFF0B1252L, 0xFF070C3DL, 0xFFFFFFFFL, 0xFFB6A9E6L, 0xFFFF1FA6L, 0xFF0F1566L, 0xFF1D2478L, 0xFFB5128AL, 0xFFFFFFFFL, 0xFFFF7AD0L},
        // chess: green / cream
        {0, 0xFFF3F3E3L, 0xFFE4E7CFL, 0xFF1F2A14L, 0xFF6B7A57L, 0xFF6E9150L, 0xFF6E9150L, 0xFFF6F6E6L, 0xFFC9DDAFL, 0xFF1F2A14L, 0xFF3F6B22L},
        // absolut: lilac
        {0, 0xFFF5E6F3L, 0xFFE8CCE3L, 0xFF2B1029L, 0xFF7A5575L, 0xFF8E4B88L, 0xFFA8689FL, 0xFFF7E9F5L, 0xFFD9A5D2L, 0xFF2B1029L, 0xFF6A2F65L},
        // teg: dark slate
        {1, 0xFF1B242EL, 0xFF121A22L, 0xFFE6EDF3L, 0xFF7F8E9CL, 0xFF3A86C8L, 0xFF121A22L, 0xFF263340L, 0xFF2E5C86L, 0xFFFFFFFFL, 0xFF6DB3F2L},
        // Absolute Design 1: clean grouped light, violet accent
        {0, 0xFFFFFFFFL, 0xFFF2F1F7L, 0xFF111018L, 0xFF8B8A96L, 0xFF6D4AFFL, 0xFF6D4AFFL, 0xFFFFFFFFL, 0xFFE9E3FFL, 0xFF16112EL, 0xFF5B37F0L},
        // Absolute Design 1 Night: near-black, glowing violet
        {1, 0xFF16151CL, 0xFF0C0B10L, 0xFFF3F2F8L, 0xFF8F8D9CL, 0xFFA48BFFL, 0xFF16151CL, 0xFF221F2BL, 0xFF6444E8L, 0xFFFFFFFFL, 0xFFBBA8FFL},
        // Absolute Design 2 «Aurora»: fresh mint / teal
        {0, 0xFFFFFFFFL, 0xFFEEF4F2L, 0xFF0B1F1CL, 0xFF4A5F5BL, 0xFF0FB5A4L, 0xFF0EA39BL, 0xFFFFFFFFL, 0xFF0C7369L, 0xFFFFFFFFL, 0xFF0B8C80L},
        // Absolute Design 2 Night: deep green-black, glowing aurora teal
        {1, 0xFF131D1CL, 0xFF06100FL, 0xFFECF5F3L, 0xFFA3B7B3L, 0xFF2DD4BFL, 0xFF0F1716L, 0xFF131D1CL, 0xFF0C7369L, 0xFFFFFFFFL, 0xFF5EEAD4L},
    };

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("ahb_theme_ui", Context.MODE_PRIVATE); }

    private static void put(StringBuilder sb, String key, long color) {
        sb.append(key).append("=#").append(String.format("%08X", color & 0xFFFFFFFFL)).append('\n');
    }

    private static byte[] readAsset(Context c, String name) throws Exception {
        try (InputStream in = c.getAssets().open("ahb_themes/" + name)) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[16384]; int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            return bo.toByteArray();
        }
    }

    private static File buildFile(Context c, int i) throws Exception {
        long[] p = P[i];
        long bg = p[1], gray = p[2], text = p[3], hint = p[4], acc = p[5], bar = p[6], bIn = p[7], bOut = p[8], tOut = p[9], link = p[10];
        long onBar = 0xFFFFFFFFL;
        StringBuilder s = new StringBuilder();
        put(s, "windowBackgroundWhite", bg); put(s, "windowBackgroundGray", gray);
        put(s, "windowBackgroundWhiteBlackText", text);
        put(s, "windowBackgroundWhiteGrayText", hint); put(s, "windowBackgroundWhiteGrayText2", hint);
        put(s, "windowBackgroundWhiteGrayText3", hint); put(s, "windowBackgroundWhiteGrayText4", hint);
        put(s, "windowBackgroundWhiteGrayText5", hint); put(s, "windowBackgroundWhiteGrayText6", hint);
        put(s, "windowBackgroundWhiteGrayText7", hint); put(s, "windowBackgroundWhiteGrayText8", hint);
        put(s, "windowBackgroundWhiteBlueText", acc); put(s, "windowBackgroundWhiteBlueText2", acc);
        put(s, "windowBackgroundWhiteBlueText3", acc); put(s, "windowBackgroundWhiteBlueText4", acc);
        put(s, "windowBackgroundWhiteBlueText5", acc); put(s, "windowBackgroundWhiteBlueText6", acc);
        put(s, "windowBackgroundWhiteBlueText7", acc); put(s, "windowBackgroundWhiteBlueHeader", acc);
        put(s, "windowBackgroundWhiteBlueIcon", acc); put(s, "windowBackgroundWhiteGrayIcon", hint);
        put(s, "windowBackgroundWhiteLinkText", link); put(s, "windowBackgroundWhiteValueText", acc);
        put(s, "windowBackgroundWhiteInputField", hint); put(s, "windowBackgroundWhiteInputFieldActivated", acc);
        put(s, "windowBackgroundChecked", gray); put(s, "windowBackgroundUnchecked", bg);
        put(s, "actionBarDefault", bar); put(s, "actionBarDefaultIcon", onBar); put(s, "actionBarDefaultTitle", onBar);
        put(s, "actionBarDefaultSubtitle", onBar); put(s, "actionBarDefaultSelector", 0x33FFFFFFL);
        put(s, "actionBarDefaultSearch", onBar); put(s, "actionBarDefaultSearchPlaceholder", 0x99FFFFFFL);
        put(s, "actionBarDefaultSubmenuBackground", bg); put(s, "actionBarDefaultSubmenuItem", text);
        put(s, "actionBarDefaultSubmenuItemIcon", hint);
        put(s, "actionBarActionModeDefault", bg); put(s, "actionBarActionModeDefaultTop", gray);
        put(s, "actionBarActionModeDefaultIcon", text); put(s, "actionBarActionModeDefaultSelector", 0x22888888L);
        put(s, "dialogBackground", bg); put(s, "dialogBackgroundGray", gray);
        put(s, "dialogTextBlack", text); put(s, "dialogTextGray", hint); put(s, "dialogTextGray2", hint);
        put(s, "dialogTextGray3", hint); put(s, "dialogTextGray4", hint); put(s, "dialogTextBlue", acc);
        put(s, "dialogTextBlue2", acc); put(s, "dialogTextBlue4", acc);
        put(s, "dialogTextLink", link); put(s, "dialogLinkSelection", 0x33888888L);
        put(s, "dialogButton", acc); put(s, "dialogButtonSelector", 0x22888888L);
        put(s, "dialogInputField", hint); put(s, "dialogInputFieldActivated", acc);
        put(s, "divider", 0x22888888L); put(s, "listSelectorSDK21", 0x22888888L);
        put(s, "graySection", gray); put(s, "key_graySectionText", acc);
        put(s, "chats_name", text); put(s, "chats_message", hint); put(s, "chats_message_threeLines", hint);
        put(s, "chats_nameMessage", acc); put(s, "chats_nameMessage_threeLines", acc);
        put(s, "chats_attachMessage", acc); put(s, "chats_draft", 0xFFE05252L);
        put(s, "chats_date", hint); put(s, "chats_pinnedIcon", hint); put(s, "chats_pinnedOverlay", 0x0A888888L);
        put(s, "chats_unreadCounter", acc); put(s, "chats_unreadCounterText", onBar); put(s, "chats_unreadCounterMuted", hint);
        put(s, "chats_sentCheck", acc); put(s, "chats_sentReadCheck", acc); put(s, "chats_sentClock", hint);
        put(s, "chats_menuBackground", bg); put(s, "chats_menuItemText", text); put(s, "chats_menuItemIcon", hint);
        put(s, "chats_menuName", onBar); put(s, "chats_menuPhone", onBar); put(s, "chats_menuPhoneCats", onBar);
        put(s, "chats_menuTopBackground", bar); put(s, "chats_menuTopShadow", 0x00000000L);
        put(s, "chats_actionIcon", onBar); put(s, "chats_actionBackground", acc); put(s, "chats_actionPressedBackground", acc);
        put(s, "chat_wallpaper", gray);
        put(s, "chat_inBubble", bIn); put(s, "chat_inBubbleSelected", bIn); put(s, "chat_inBubbleShadow", 0x00000000L);
        put(s, "chat_outBubble", bOut); put(s, "chat_outBubbleSelected", bOut); put(s, "chat_outBubbleShadow", 0x00000000L);
        if (IDS[i].startsWith("design2")) aurora(s, P[i][0] == 1, bg, gray, text, hint, acc);
        put(s, "chat_messageTextIn", text); put(s, "chat_messageTextOut", tOut);
        put(s, "chat_messageLinkIn", link); put(s, "chat_messageLinkOut", link);
        put(s, "chat_inTimeText", hint); put(s, "chat_outTimeText", tOut);
        put(s, "chat_outSentCheck", tOut); put(s, "chat_outSentCheckSelected", tOut);
        put(s, "chat_outSentCheckRead", tOut); put(s, "chat_outSentCheckReadSelected", tOut);
        put(s, "chat_outSentClock", tOut); put(s, "chat_inSentClock", hint);
        put(s, "chat_inReplyLine", acc); put(s, "chat_outReplyLine", tOut);
        put(s, "chat_inReplyNameText", acc); put(s, "chat_outReplyNameText", tOut);
        put(s, "chat_inReplyMessageText", text); put(s, "chat_outReplyMessageText", tOut);
        put(s, "chat_inReplyMediaMessageText", hint); put(s, "chat_outReplyMediaMessageText", tOut);
        put(s, "chat_inForwardedNameText", acc); put(s, "chat_outForwardedNameText", tOut);
        put(s, "chat_inViaBotNameText", acc); put(s, "chat_outViaBotNameText", tOut);
        put(s, "chat_inSiteNameText", acc); put(s, "chat_outSiteNameText", tOut);
        put(s, "chat_inLoader", acc); put(s, "chat_outLoader", tOut);
        put(s, "chat_messagePanelBackground", bg); put(s, "chat_messagePanelText", text);
        put(s, "chat_messagePanelHint", hint); put(s, "chat_messagePanelIcons", hint);
        put(s, "chat_messagePanelSend", acc); put(s, "chat_messagePanelCursor", acc);
        put(s, "chat_messagePanelShadow", 0x22000000L);
        put(s, "chat_serviceBackground", 0x66000000L); put(s, "chat_serviceBackgroundSelected", 0x88000000L);
        put(s, "chat_serviceText", 0xFFFFFFFFL); put(s, "chat_serviceLink", 0xFFFFFFFFL); put(s, "chat_serviceIcon", 0xFFFFFFFFL);
        put(s, "chat_topPanelBackground", bg); put(s, "chat_topPanelTitle", acc); put(s, "chat_topPanelMessage", hint);
        put(s, "chat_emojiPanelBackground", bg); put(s, "chat_emojiPanelBackspace", hint);
        put(s, "chat_emojiPanelIcon", hint); put(s, "chat_emojiPanelIconSelected", acc);
        put(s, "chat_unreadMessagesStartBackground", bg); put(s, "chat_unreadMessagesStartText", acc);
        put(s, "profile_title", onBar); put(s, "profile_status", 0xCCFFFFFFL);
        put(s, "profile_actionIcon", onBar); put(s, "profile_actionBackground", acc);
        put(s, "switchTrack", hint); put(s, "switchTrackChecked", acc);
        put(s, "switchTrackBlue", hint); put(s, "switchTrackBlueChecked", acc);
        put(s, "switchTrackBlueThumb", onBar); put(s, "switchTrackBlueThumbChecked", onBar);
        put(s, "switch2Track", hint); put(s, "switch2TrackChecked", acc);
        put(s, "checkbox", acc); put(s, "checkboxCheck", onBar); put(s, "checkboxDisabled", hint);
        put(s, "fastScrollActive", acc); put(s, "fastScrollInactive", hint); put(s, "fastScrollText", onBar);
        put(s, "inappPlayerBackground", bg); put(s, "inappPlayerTitle", acc); put(s, "inappPlayerPerformer", hint);
        put(s, "inappPlayerClose", hint); put(s, "emptyListPlaceholder", hint);
        put(s, "progressCircle", acc); put(s, "featuredStickers_addButton", acc);
        put(s, "player_actionBarTitle", text); put(s, "player_actionBarSubtitle", hint); put(s, "player_actionBarItems", hint); put(s, "player_button", hint); put(s, "player_progress", acc);

        byte[] head = s.toString().getBytes(StandardCharsets.UTF_8);
        byte[] img;
        // a calmer picture for the chat background when the design has one (e.g. design2_chat.jpg)
        try { img = readAsset(c, IDS[i] + "_chat.jpg"); } catch (Throwable e) { img = readAsset(c, IDS[i] + ".jpg"); }
        File f = new File(c.getCacheDir(), "AHbsolute-" + NAMES[i] + ".attheme");
        try (FileOutputStream o = new FileOutputStream(f)) {
            o.write(head);
            if (AHbsoluteUi.wallpaper(c)) {
                o.write("WPS\n".getBytes(StandardCharsets.UTF_8));
                o.write(img);
                o.write("\nWPE\n".getBytes(StandardCharsets.UTF_8));
            }
        }
        return f;
    }

    /**
     * Absolute Design 2 «Aurora»: the full palette — folder tabs, bottom glass tabs, glass panels, counters, avatars,
     * floating button, chat header and input, menus, sheets, switches, profile. Key names verified against Telegram's
     * ThemeColors (13.3.1).
     */
    private static void aurora(StringBuilder s, boolean dark, long bg, long gray, long text, long hint, long acc) {
        final long TEAL = 0xFF14B8A6L, CYAN = 0xFF22D3EEL, INDIGO = 0xFF818CF8L, MINT = 0xFF5EEAD4L;
        long accent = dark ? MINT : 0xFF0D9488L;
        long onAccent = dark ? 0xFF04201CL : 0xFFFFFFFFL;
        long glassBase = dark ? 0xFF101A19L : 0xFFF7FBFAL;
        // your messages: deep teal → indigo diagonal (white text ≥ 4.5:1 on the whole bubble)
        put(s, "chat_outBubble", 0xFF0C7369L); put(s, "chat_outBubbleSelected", 0xFF0C7369L);
        put(s, "chat_outBubbleGradient", 0xFF5457E8L);
        put(s, "chat_outBubbleGradientSelectedOverlay", 0x14000000L);
        // liquid glass panels (top panel, bottom tabs, chat header, input island, menus, sheets)
        put(s, "glass_targetMainTabs", glassBase); put(s, "glass_targetMainTopPanel", glassBase);
        put(s, "glass_tabUnselected", hint); put(s, "glass_tabSelected", accent); put(s, "glass_tabSelectedText", accent);
        put(s, "glass_defaultIcon", dark ? 0xFF9FB7B2L : 0xFF5F7570L); put(s, "glass_defaultText", text);
        put(s, "chat_topPanelBackground", glassBase); put(s, "chat_messagePanelBackground", glassBase);
        put(s, "actionBarDefaultSubmenuBackground", dark ? 0xFF131D1CL : 0xFFFFFFFFL);
        put(s, "actionBarDefaultSubmenuSeparator", dark ? 0x14FFFFFFL : 0x0F000000L);
        put(s, "undo_background", dark ? 0xEE16221FL : 0xEE0E1A17L);
        // folder tabs
        put(s, "actionBarTabActiveText", accent); put(s, "actionBarTabUnactiveText", hint);
        put(s, "actionBarTabLine", accent); put(s, "actionBarTabSelector", dark ? 0x1A5EEAD4L : 0x140D9488L);
        put(s, "chats_tabUnreadActiveBackground", accent); put(s, "chats_tabUnreadUnactiveBackground", hint);
        // chat list
        put(s, "chats_unreadCounter", TEAL); put(s, "chats_unreadCounterMuted", dark ? 0xFF3A4A47L : 0xFFB4C4C0L);
        put(s, "chats_unreadCounterText", 0xFFFFFFFFL); put(s, "chats_mentionIcon", 0xFFFFFFFFL);
        put(s, "dialogReactionMentionBackground", 0xFFF472B6L); put(s, "chats_onlineCircle", MINT);
        put(s, "chats_secretName", accent); put(s, "chats_secretIcon", accent);
        put(s, "chats_verifiedBackground", CYAN); put(s, "chats_verifiedCheck", 0xFFFFFFFFL);
        put(s, "chats_sentCheck", accent); put(s, "chats_sentReadCheck", accent);
        put(s, "topics_unreadCounter", TEAL); put(s, "topics_unreadCounterMuted", dark ? 0xFF3A4A47L : 0xFFB4C4C0L);
        put(s, "dialogSearchBackground", dark ? 0xFF16221FL : 0xFFEAF3F1L); put(s, "dialogSearchHint", hint);
        put(s, "dialogSearchIcon", hint); put(s, "dialogSearchText", text);
        put(s, "groupcreate_cursor", accent);
        // floating button (now featuredStickers_addButton in Telegram)
        put(s, "featuredStickers_addButton", TEAL); put(s, "featuredStickers_addButtonPressed", 0xFF0F9488L);
        put(s, "featuredStickers_buttonText", 0xFFFFFFFFL); put(s, "chats_actionIcon", 0xFFFFFFFFL);
        // avatars without a photo: aurora pairs (top → bottom gradient)
        long[][] av = {
                {0xFFFF8A8AL, 0xFFE0457BL}, {0xFFFFB86BL, 0xFFF0743EL}, {0xFFB79CFFL, 0xFF7C5CF2L},
                {0xFF6BE3B0L, 0xFF14B8A6L}, {0xFF5EEAD4L, 0xFF0891B2L}, {0xFF7DD3FCL, 0xFF6366F1L}, {0xFFF9A8D4L, 0xFFD946EFL}};
        String[] names = {"Red", "Orange", "Violet", "Green", "Cyan", "Blue", "Pink"};
        for (int k = 0; k < names.length; k++) {
            put(s, "avatar_background" + names[k], av[k][0]);
            put(s, "avatar_background2" + names[k], av[k][1]);
        }
        put(s, "avatar_backgroundSaved", CYAN); put(s, "avatar_background2Saved", INDIGO);
        put(s, "avatar_backgroundArchived", dark ? 0xFF2A3A37L : 0xFFB4C4C0L); put(s, "avatar_backgroundArchivedHidden", TEAL);
        put(s, "avatar_text", 0xFFFFFFFFL);
        put(s, "avatar_backgroundActionBarBlue", dark ? 0xFF0F1716L : 0xFF0EA39BL);
        put(s, "avatar_subtitleInProfileBlue", dark ? MINT : 0xFFD5F4EDL); put(s, "avatar_actionBarSelectorBlue", 0x33FFFFFFL);
        // chat header + input
        put(s, "chat_status", accent);
        put(s, "chat_messagePanelVoiceBackground", TEAL); put(s, "chat_messagePanelVoicePressed", 0xFF0F9488L);
        put(s, "key_chat_messagePanelVoiceLock", hint); put(s, "key_chat_messagePanelVoiceLockBackground", glassBase);
        put(s, "chat_recordedVoiceDot", 0xFFF472B6L); put(s, "chat_recordTime", hint); put(s, "chat_recordVoiceCancel", accent);
        put(s, "chat_attachCheckBoxBackground", TEAL);
        put(s, "chat_inReactionButtonBackground", dark ? 0x332DD4BFL : 0x220D9488L); put(s, "chat_outReactionButtonBackground", 0x33FFFFFFL);
        put(s, "chat_inReactionButtonText", accent); put(s, "chat_outReactionButtonText", 0xFFFFFFFFL);
        // menus, sheets, dialogs
        put(s, "dialogIcon", hint); put(s, "dialogLineProgress", TEAL); put(s, "dialogLineProgressBackground", dark ? 0x22FFFFFFL : 0x14000000L);
        put(s, "dialogScrollGlow", gray); put(s, "dialogGrayLine", dark ? 0x14FFFFFFL : 0x12000000L); put(s, "dialogShadowLine", dark ? 0x14FFFFFFL : 0x12000000L);
        put(s, "dialogFloatingButton", TEAL); put(s, "dialogFloatingIcon", 0xFFFFFFFFL); put(s, "dialogRoundCheckBoxCheck", 0xFFFFFFFFL);
        put(s, "dialogRadioBackground", hint); put(s, "dialogRadioBackgroundChecked", TEAL);
        put(s, "dialogCheckboxSquareBackground", TEAL); put(s, "dialogCheckboxSquareCheck", 0xFFFFFFFFL); put(s, "dialogCheckboxSquareUnchecked", hint);
        put(s, "windowBackgroundGrayShadow", 0x00000000L);
        // switches, checkboxes, radios
        put(s, "radioBackground", hint); put(s, "radioBackgroundChecked", TEAL);
        put(s, "checkboxSquareBackground", TEAL); put(s, "checkboxSquareCheck", 0xFFFFFFFFL); put(s, "checkboxSquareUnchecked", hint);
        put(s, "switchTrackBlueSelector", 0x1A14B8A6L); put(s, "switchTrackBlueSelectorChecked", 0x2614B8A6L);
        put(s, "switchTrack", dark ? 0xFF2A3A37L : 0xFFC9D6D3L); put(s, "switchTrackChecked", TEAL);
        put(s, "switch2Track", dark ? 0xFF2A3A37L : 0xFFC9D6D3L); put(s, "switch2TrackChecked", TEAL);
        put(s, "switchTrackBlue", dark ? 0xFF2A3A37L : 0xFFC9D6D3L); put(s, "switchTrackBlueChecked", TEAL);
        // profile
        put(s, "profile_actionBackground", TEAL); put(s, "profile_actionPressedBackground", 0xFF0F9488L); put(s, "profile_actionIcon", 0xFFFFFFFFL);
        put(s, "profile_verifiedBackground", CYAN); put(s, "profile_verifiedCheck", 0xFFFFFFFFL); put(s, "profile_creatorIcon", accent);
        put(s, "profile_tabText", hint); put(s, "profile_tabSelectedText", accent); put(s, "profile_tabSelectedLine", accent);
        put(s, "profile_tabSelector", dark ? 0x1A5EEAD4L : 0x140D9488L);
        // links, accents everywhere
        put(s, "windowBackgroundWhiteBlueButton", accent); put(s, "windowBackgroundWhiteBlueIcon", accent);
        put(s, "listSelectorSDK21", dark ? 0x145EEAD4L : 0x0F0D9488L);
        put(s, "fastScrollActive", TEAL);
    }

    private static Method findStaticMethod(Class<?> cl, String name, int params) {
        for (Class<?> k = cl; k != null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == params) { m.setAccessible(true); return m; }
            }
        }
        return null;
    }

    private static void setField(Object o, String name, Object v) {
        for (Class<?> k = o.getClass(); k != null; k = k.getSuperclass()) {
            try { java.lang.reflect.Field f = k.getDeclaredField(name); f.setAccessible(true); f.set(o, v); return; } catch (Throwable ignored) { }
        }
    }

    /**
     * Sets the chat wallpaper through the same mechanism as "Chat Settings -> Change Chat Wallpaper -> From Gallery"
     * (OverrideWallpaperInfo of the active theme + the file files/wallpaper.jpg). i < 0 clears it.
     * Returns a short status for the diagnostics.
     */
    private static String wallpaperOverride(Context c, int i) {
        try {
            Class<?> theme = Class.forName("org.telegram.ui.ActionBar.Theme");
            Method ga = findStaticMethod(theme, "getActiveTheme", 0);
            if (ga == null) return "getActiveTheme not found";
            Object active = ga.invoke(null);
            if (active == null) return "no active theme";
            Method set = null;
            for (Method m : active.getClass().getMethods()) {
                if (m.getName().equals("setOverrideWallpaper") && m.getParameterTypes().length == 1) set = m;
            }
            if (set == null) return "setOverrideWallpaper not found";
            if (i < 0) {
                set.invoke(active, new Object[]{null});
            } else {
                Class<?> al = Class.forName("org.telegram.messenger.ApplicationLoader");
                File dir = (File) findStaticMethod(al, "getFilesDirFixed", 0).invoke(null);
                // own, unique file name: Telegram deletes the file of the previous override wallpaper when a new one
                // is set, so reusing Telegram's "wallpaper.jpg" made the fresh picture disappear (wallpaper fell back to default)
                String name = WP_PREFIX + IDS[i] + "_" + System.currentTimeMillis() + ".jpg";
                File f = new File(dir, name);
                byte[] wpBytes;
                try { wpBytes = readAsset(c, IDS[i] + "_chat.jpg"); } catch (Throwable e) { wpBytes = readAsset(c, IDS[i] + ".jpg"); }
                try (FileOutputStream o = new FileOutputStream(f)) { o.write(wpBytes); }
                Class<?> owi = Class.forName("org.telegram.ui.ActionBar.Theme$OverrideWallpaperInfo");
                java.lang.reflect.Constructor<?> ct = owi.getDeclaredConstructor();
                ct.setAccessible(true);
                Object info = ct.newInstance();
                setField(info, "fileName", name);
                setField(info, "originalFileName", name);
                setField(info, "slug", "");
                setField(info, "intensity", 1f);
                setField(info, "isBlurred", Boolean.FALSE);
                setField(info, "isMotion", Boolean.FALSE);
                set.invoke(active, info);
            }
            String r = "wallpaper " + (i < 0 ? "cleared" : "set (" + IDS[i] + ")");
            Method rl = findStaticMethod(theme, "reloadWallpaper", 1);
            if (rl != null && rl.getParameterTypes()[0] == boolean.class) { rl.invoke(null, true); r += ", reloaded"; }
            else {
                rl = findStaticMethod(theme, "reloadWallpaper", 0);
                if (rl != null) { rl.invoke(null); r += ", reloaded"; }
            }
            try {
                Class<?> nc = Class.forName("org.telegram.messenger.NotificationCenter");
                int id = nc.getField("didSetNewWallpapper").getInt(null);
                Object inst = nc.getMethod("getGlobalInstance").invoke(null);
                for (Method m : nc.getMethods()) {
                    if (m.getName().equals("postNotificationName") && m.getParameterTypes().length == 2 && m.getParameterTypes()[0] == int.class) {
                        m.invoke(inst, id, new Object[0]); r += ", notified"; break;
                    }
                }
            } catch (Throwable ignored) { }
            return r;
        } catch (Throwable e) {
            Throwable r = e instanceof java.lang.reflect.InvocationTargetException && e.getCause() != null ? e.getCause() : e;
            return "wallpaper error: " + r;
        }
    }

    private static final String WP_PREFIX = "ahb_wp_";
    private static long lastEnsure;

    private static Object field(Object o, String name) {
        for (Class<?> k = o.getClass(); k != null; k = k.getSuperclass()) {
            try { java.lang.reflect.Field f = k.getDeclaredField(name); f.setAccessible(true); return f.get(o); } catch (Throwable ignored) { }
        }
        return null;
    }

    /**
     * Called when a screen of the app resumes: if an AHbsolute theme with "chat wallpaper from theme" is active and the
     * chat wallpaper got lost (no override or its file is missing), it is put back. A wallpaper the user picked himself
     * in Telegram (existing file, not ours) is left alone.
     */
    public static void ensureWallpaper(Context c) {
        try {
            long now = System.currentTimeMillis();
            if (now - lastEnsure < 4000) return;
            lastEnsure = now;
            if (c == null || !AHbsoluteUi.wallpaper(c)) return;
            int idx = indexOf(selectedId(c));
            if (idx < 0) return;
            Class<?> theme = Class.forName("org.telegram.ui.ActionBar.Theme");
            Method ga = findStaticMethod(theme, "getActiveTheme", 0);
            Object active = ga == null ? null : ga.invoke(null);
            if (active == null) return;
            Object ow = field(active, "overrideWallpaper");
            boolean lost = ow == null;
            if (!lost) {
                Object fn = field(ow, "fileName");
                String name = fn == null ? "" : fn.toString();
                Class<?> al = Class.forName("org.telegram.messenger.ApplicationLoader");
                File dir = (File) findStaticMethod(al, "getFilesDirFixed", 0).invoke(null);
                // no picture file (Telegram's default background) or the file is gone
                lost = name.isEmpty() || !new File(dir, name).exists();
            }
            if (lost) AHbsoluteUi.diag("d_theme", "chat wallpaper restored: " + wallpaperOverride(c, idx));
        } catch (Throwable e) {
            AHbsoluteUi.diag("d_theme", "ensure error: " + e);
        }
    }

    private static Method find(Class<?> cl, String name, int params) {
        for (Method m : cl.getMethods()) {
            if (m.getName().equals(name) && m.getParameterTypes().length == params) return m;
        }
        return null;
    }

    private static void noAutoNight(Class<?> theme) {
        try { theme.getField("selectedAutoNightType").setInt(null, 0); } catch (Throwable ignore) { }
        try { Method m = find(theme, "saveAutoNightThemeConfig", 0); if (m != null) m.invoke(null); } catch (Throwable ignore) { }
    }

    private static void applyInfo(Class<?> theme, Object info) throws Exception {
        for (Method m : theme.getMethods()) {
            Class<?>[] pt = m.getParameterTypes();
            if (m.getName().equals("applyTheme") && pt.length == 2 && pt[0].isInstance(info) && pt[1] == boolean.class) {
                m.invoke(null, info, false);
                return;
            }
        }
        throw new NoSuchMethodException("Theme.applyTheme(ThemeInfo, boolean)");
    }

    /** returns null on success, otherwise an error text */
    public static String apply(Context c, int i) {
        try {
            File f = buildFile(c, i);
            Class<?> theme = Class.forName("org.telegram.ui.ActionBar.Theme");
            noAutoNight(theme);
            Method m = null;
            for (Method x : theme.getMethods()) {
                if (x.getName().equals("applyThemeFile") && x.getParameterTypes().length == 4 && x.getParameterTypes()[0] == File.class) m = x;
            }
            if (m == null) return "Theme.applyThemeFile not found";
            Object info = m.invoke(null, f, "AHbsolute " + NAMES[i], null, false);
            if (info == null) return "applyThemeFile returned null";
            applyInfo(theme, info);
            prefs(c).edit().putString("sel", IDS[i]).apply();
            String wp = wallpaperOverride(c, AHbsoluteUi.wallpaper(c) ? i : -1);
            AHbsoluteUi.diag("d_theme", "applied " + IDS[i] + "; " + wp);
            return null;
        } catch (Throwable e) {
            Throwable r = e.getCause() != null ? e.getCause() : e;
            AHbsoluteUi.diag("d_theme", "error: " + r.getClass().getSimpleName() + ": " + r.getMessage());
            return r.getClass().getSimpleName() + ": " + r.getMessage();
        }
    }

    /** index of a theme id, -1 if unknown */
    public static int indexOf(String id) {
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
        return -1;
    }

    public static String selectedId(Context c) {
        try { return c == null ? "" : prefs(c).getString("sel", ""); } catch (Throwable e) { return ""; }
    }

    /** re-applies the currently selected AHbsolute theme (used when the wallpaper switch changes) */
    public static void reapply(Context c) {
        String sel = prefs(c).getString("sel", "");
        for (int i = 0; i < IDS.length; i++) {
            if (IDS[i].equals(sel)) { apply(c, i); return; }
        }
    }

    /** back to Telegram's regular day theme */
    public static String reset(Context c) {
        try {
            Class<?> theme = Class.forName("org.telegram.ui.ActionBar.Theme");
            Method g = null;
            for (Method x : theme.getMethods()) {
                if (x.getName().equals("getTheme") && x.getParameterTypes().length == 1 && x.getParameterTypes()[0] == String.class) g = x;
            }
            if (g == null) return "Theme.getTheme not found";
            Object info = g.invoke(null, "Blue");
            if (info == null) return "default theme not found";
            applyInfo(theme, info);
            prefs(c).edit().remove("sel").apply();
            AHbsoluteUi.diag("d_theme", "default theme; " + wallpaperOverride(c, -1));
            return null;
        } catch (Throwable e) {
            Throwable r = e.getCause() != null ? e.getCause() : e;
            return r.getClass().getSimpleName() + ": " + r.getMessage();
        }
    }

    private static int dp(Context c, float v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    /** Adds the "THEMES" block to a vertical LinearLayout. Colors are passed in so it fits both Telegram's and plain Android styling. */
    public static void addSection(Context c, LinearLayout content, int headerColor, int textColor, int hintColor, Runnable refresh) {
        TextView head = new TextView(c);
        head.setText(t("ТЕМЫ (вместо светлой/тёмной)", "THEMES (replace light/dark)"));
        head.setTextSize(13);
        head.setTextColor(headerColor);
        head.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        head.setPadding(dp(c, 20), dp(c, 18), dp(c, 20), dp(c, 6));
        content.addView(head);

        String sel = prefs(c).getString("sel", "");
        for (int i = 0; i <= IDS.length; i++) {
            final int idx = i;
            boolean isReset = i == IDS.length;
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(c, 20), dp(c, 8), dp(c, 20), dp(c, 8));
            row.setBackgroundResource(android.R.drawable.list_selector_background);
            ImageView iv = new ImageView(c);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            if (!isReset) {
                try {
                    BitmapFactory.Options o = new BitmapFactory.Options();
                    o.inSampleSize = 8;
                    byte[] d = readAsset(c, IDS[i] + ".jpg");
                    Bitmap b = BitmapFactory.decodeByteArray(d, 0, d.length, o);
                    iv.setImageBitmap(b);
                } catch (Throwable e) { iv.setBackgroundColor(Color.GRAY); }
            } else {
                iv.setBackgroundColor(0xFFDDDDDD);
            }
            row.addView(iv, new LinearLayout.LayoutParams(dp(c, 36), dp(c, 36)));
            TextView label = new TextView(c);
            String name = isReset ? t("Стандартная тема Telegram", "Default Telegram theme") : NAMES[i];
            label.setText(name + (!isReset && IDS[i].equals(sel) ? "   ✓" : ""));
            label.setTextSize(16);
            label.setTextColor(textColor);
            label.setPadding(dp(c, 16), 0, 0, 0);
            row.addView(label);
            row.setOnClickListener(v -> {
                String err = isReset ? reset(c) : apply(c, idx);
                if (err == null) {
                    Toast.makeText(c, t("Готово. Полностью закройте Telegram (смахните из недавних) и откройте снова.",
                            "Done. Fully close Telegram (swipe it away from recents) and open it again."), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(c, t("Не удалось применить тему: ", "Could not apply theme: ") + err, Toast.LENGTH_LONG).show();
                }
                if (refresh != null) refresh.run();
            });
            content.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        TextView note = new TextView(c);
        note.setText(t("Тема применяется ко всему приложению вместо светлой/тёмной. Автосмена дневной/ночной темы отключается.",
                "The theme is applied app-wide instead of light/dark. Automatic day/night switching is turned off."));
        note.setTextSize(12);
        note.setTextColor(hintColor);
        note.setPadding(dp(c, 20), dp(c, 10), dp(c, 20), dp(c, 10));
        content.addView(note);
    }
}
