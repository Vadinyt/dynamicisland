package dev.android.dynamicisland.settings;

import static org.junit.Assert.*;
import android.content.SharedPreferences;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import org.json.JSONException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class SettingsBackupTest {
    private SharedPreferences prefs() {
        SharedPreferences prefs = RuntimeEnvironment.getApplication().getSharedPreferences("backup-test", 0);
        prefs.edit().clear().commit();
        return prefs;
    }

    @Test public void roundTripPreservesTypesRulesAndListsButNotTemporaryPreview() throws Exception {
        SharedPreferences prefs = prefs();
        prefs.edit().putBoolean(ModuleSettings.KEY_I_MODE, true)
                .putInt(ModuleSettings.KEY_ACCENT_COLOR, -2053763)
                .putString(ModuleSettings.KEY_RULES_CUSTOM, "{\"smart_rules\":[]}")
                .putStringSet(ModuleSettings.KEY_APPS_LISTED, Set.of("app.valenced"))
                .putStringSet(ModuleSettings.KEY_RULES_DISABLED, Set.of("food"))
                .putLong(ModuleSettings.KEY_PILL_PREVIEW_UNTIL, 12345L).commit();
        byte[] bytes = SettingsBackup.encode(prefs);
        Map<String, Object> restored = SettingsBackup.decode(new ByteArrayInputStream(bytes));
        assertEquals(5, restored.size());
        prefs.edit().clear().putBoolean(ModuleSettings.KEY_HAPTICS, false).putString("unrelated", "keep").commit();
        assertTrue(SettingsBackup.restore(prefs, restored));
        assertTrue(prefs.getBoolean(ModuleSettings.KEY_I_MODE, false));
        assertEquals(-2053763, prefs.getInt(ModuleSettings.KEY_ACCENT_COLOR, 0));
        assertEquals(Set.of("app.valenced"), prefs.getStringSet(ModuleSettings.KEY_APPS_LISTED, null));
        assertEquals(Set.of("food"), prefs.getStringSet(ModuleSettings.KEY_RULES_DISABLED, null));
        assertEquals("{\"smart_rules\":[]}", prefs.getString(ModuleSettings.KEY_RULES_CUSTOM, null));
        assertFalse(prefs.contains(ModuleSettings.KEY_HAPTICS));
        assertFalse(prefs.contains(ModuleSettings.KEY_PILL_PREVIEW_UNTIL));
        assertEquals("keep", prefs.getString("unrelated", null));
    }

    @Test public void badTypeAndUnknownKeyAreRejectedWithoutEditingSettings() throws Exception {
        SharedPreferences prefs = prefs();
        prefs.edit().putBoolean(ModuleSettings.KEY_I_MODE, true).commit();
        for (String values : new String[]{"{\"i_mode\":1}", "{\"unknown\":true}", "{\"apps_listed\":[12]}", "{\"accent_color\":2147483648}"}) {
            String json = "{\"format\":\"dev.android.dynamicisland.settings\",\"version\":1,\"settings\":" + values + "}";
            assertThrows(JSONException.class, () -> SettingsBackup.decode(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8))));
        }
        assertTrue(prefs.getBoolean(ModuleSettings.KEY_I_MODE, false));
    }
}
