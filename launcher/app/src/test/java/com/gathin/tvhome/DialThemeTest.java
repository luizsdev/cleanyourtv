package com.gathin.tvhome;

import org.junit.Test;
import java.util.HashSet;
import static org.junit.Assert.*;

public class DialThemeTest {
    @Test public void layoutsKeepIndependentSizingAndOriginalKeys() {
        HashSet<String> keys = new HashSet<>();
        for (DialTheme theme : DialTheme.values()) {
            assertTrue(keys.add(theme.key("columns")));
            assertTrue(keys.add(theme.key(Config.ROWS_BELOW_DOCK_KEY)));
            if (theme.strip()) assertEquals(0, theme.rows);
        }
        assertEquals("columns", DialTheme.ORIGINAL.key("columns"));
        assertEquals(Config.ROWS_BELOW_DOCK_KEY, DialTheme.ORIGINAL.key(Config.ROWS_BELOW_DOCK_KEY));
    }
}
