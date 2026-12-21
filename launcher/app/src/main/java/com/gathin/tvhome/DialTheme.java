package com.gathin.tvhome;

import android.content.SharedPreferences;

/** Built-in layouts share the upstream adapter, navigation and app ordering. */
enum DialTheme {
    SEVENTIES("’70s", "Large favorites", 4, 0, R.drawable.dial_seventies, 0xffffc674),
    TERMINAL("Terminal", "Text directory", 2, 0, 0, 0xff68ff99),
    EIGHTIES("’80s", "Low arcade strip", 6, 0, R.drawable.dial_eighties, 0xffff94ea),
    NINETIES("’90s", "Compact grid", 7, 3, R.drawable.dial_nineties, 0xff71fff4),
    WAVE("PS3", "Favorites and a second row", 5, 1, R.drawable.dial_wave, 0xffbedaff),
    BLUE("PS4", "Labeled app grid", 5, 2, R.drawable.dial_blue, 0xffffffff),
    CINEMA("PS5", "Focused app artwork", 5, 0, R.drawable.dial_cinema, 0xffffe7c0),
    ORIGINAL("CleanYourTV", "Original layout or external theme", 0, 0, 0, 0xffffffff);

    final String title, detail;
    final int columns, rows, art, accent;

    DialTheme(String title, String detail, int columns, int rows, int art, int accent) {
        this.title = title;
        this.detail = detail;
        this.columns = columns;
        this.rows = rows;
        this.art = art;
        this.accent = accent;
    }

    static DialTheme read(SharedPreferences prefs, boolean external) {
        String id = prefs.getString("dial_theme", null);
        for (DialTheme item : values()) if (item.name().equals(id)) return item;
        return external ? ORIGINAL : SEVENTIES;
    }

    boolean strip() {
        return this == SEVENTIES || this == EIGHTIES || this == CINEMA;
    }

    String key(String base) {
        return this == ORIGINAL ? base : name() + "_" + base;
    }
}
