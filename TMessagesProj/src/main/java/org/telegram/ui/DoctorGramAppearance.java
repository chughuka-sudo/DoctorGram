package org.telegram.ui;

import java.util.Locale;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.ThemeBind;

public final class DoctorGramAppearance {
    private static final String AMOLED_KEY = "doctorgram_amoled_enabled_v1";
    private DoctorGramAppearance() {}

    public static boolean isAmoledEnabled() {
        return MessagesController.getGlobalMainSettings().getBoolean(AMOLED_KEY, false);
    }

    public static void setAmoledEnabled(boolean enabled) {
        MessagesController.getGlobalMainSettings().edit().putBoolean(AMOLED_KEY, enabled).apply();
        AndroidUtilities.runOnUIThread(() -> {
            ThemeBind.updateAll();
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.needCheckSystemBarColors);
        });
    }

    public static boolean isAmoledBackgroundColorKey(String key) {
        if (key == null || key.isEmpty()) return false;
        String n = key.toLowerCase(Locale.US);
        return n.equals("windowbackgroundwhite") || n.equals("windowbackgroundgray")
            || n.equals("windowbackgroundgrayshadow") || n.equals("graysection")
            || n.equals("dialogbackground") || n.equals("dialogbackgroundgray")
            || n.equals("dialogtopbackground") || n.equals("dialogsearchbackground")
            || n.equals("actionbardefault") || n.equals("actionbaractionmodedefault")
            || n.equals("actionbardefaultsubmenubackground") || n.equals("actionbardefaultarchived")
            || n.equals("chats_menubackground") || n.equals("chats_archivebackground")
            || n.equals("chats_menutopbackground") || n.equals("chat_wallpaper")
            || n.startsWith("chat_inbubble") || n.startsWith("chat_outbubble")
            || n.equals("chat_messagepanelbackground") || n.equals("chat_toppanelbackground")
            || n.equals("chat_emojipanelbackground") || n.equals("chat_emojisearchbackground")
            || n.equals("chat_botkeyboardbuttonbackground") || n.equals("chat_servicebackground")
            || n.equals("chat_selectedbackground") || n.equals("profile_actionbackground")
            || n.equals("profile_tabselector") || n.equals("player_background")
            || n.equals("inappplayerbackground") || n.equals("voipgroup_dialogbackground")
            || n.equals("voipgroup_listviewbackground");
    }

    public static boolean isAmoledTextColorKey(String key) {
        if (key == null || key.isEmpty()) return false;
        String n = key.toLowerCase(Locale.US);
        if (n.contains("background") || n.contains("selection") || n.contains("cursor")
            || n.contains("selector") || n.contains("shadow") || n.contains("progress")
            || n.contains("icon") || n.contains("underline") || n.contains("border")
            || n.contains("stroke") || n.contains("gradient") || n.contains("checkbox")
            || n.contains("radiobutton")) return false;
        return n.contains("text") || n.contains("name") || n.contains("message")
            || n.contains("title") || n.contains("subtitle") || n.contains("hint")
            || n.contains("link") || n.contains("header") || n.contains("value")
            || n.contains("caption") || n.contains("status") || n.contains("phone")
            || n.contains("duration") || n.contains("performer") || n.contains("empty")
            || n.contains("description") || n.contains("time") || n.contains("author")
            || n.contains("label");
    }
}
