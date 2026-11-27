package dev.android.dynamicisland.settings;

import android.content.SharedPreferences;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/** Versioned, typed settings backups. Validate the entire document before editing the preference store. */
final class SettingsBackup {
    static final int MAX_BYTES = 1024 * 1024;
    private static final String FORMAT = "dev.android.dynamicisland.settings";
    private enum Kind { BOOLEAN, INTEGER, STRING, STRING_SET }
    private static final Map<String, Kind> TYPES = types();

    private static Map<String, Kind> types() {
        Map<String, Kind> types = new HashMap<>();
        types.put(ModuleSettings.KEY_TRANSITION_BLUR, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PILL_OUTLINE, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PAUSED_TIMEOUT_S, Kind.INTEGER);
        types.put(ModuleSettings.KEY_AUTO_COLLAPSE_S, Kind.INTEGER);
        types.put(ModuleSettings.KEY_CARD_HEADER, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_VISUALIZER, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_COLOR_ICONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_SHADE_MEDIA, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_EVENT_CHARGING, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_EVENT_RINGER, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_EVENT_BLUETOOTH, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_HAPTICS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_LOW_PERFORMANCE, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_STILL_MUSIC, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_STATIC_WAVEFORM, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_LIMIT_FRAME_RATE, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_STILL_ICONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_LEGACY_ANIMATION, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_I_MODE, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_ALWAYS_VISIBLE, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_NOTCH_STYLE, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_CHARGING_TEXT, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_SWIPE_UP_HIDES, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_SWIPE_DOWN_OPENS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_HEADS_UP_ISLAND, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_PROGRESS_NOTIFICATIONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_ALL_NOTIFICATIONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_INCLUDE_SILENT_NOTIFICATIONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_INCLUDE_SYSTEM_NOTIFICATIONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_SYSTEM_POPUP_STYLE, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_HIDE_PROGRESS_ORIGINALS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_SMART_RULES, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_SHOW_IN_FULLSCREEN, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_SHOW_IN_LANDSCAPE, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_PILL_ANCHOR, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PILL_X_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PILL_Y_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PILL_H_PCT, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PILL_MIN_W_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PILL_MAX_W_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PILL_KEEP_WIDTH, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_HOLE_MODE, Kind.INTEGER);
        types.put(ModuleSettings.KEY_HOLE_D_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_HOLE_X_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_HOLE_Y_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_HOLE_TEXT_PADDING_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_FOREGROUND_NOTIFICATIONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_AUTO_OPEN_CARDS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_AUTO_OPEN_S, Kind.INTEGER);
        types.put(ModuleSettings.KEY_EXPERIMENTAL_RECOVERY, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_COMPACT_EVENT_ICONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_HIDE_BATTERY_ICON, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_ACCENT_CUSTOM, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_ACCENT_COLOR, Kind.INTEGER);
        types.put(ModuleSettings.KEY_ACCENT_SYSTEM, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_EVENT_TOGGLES, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_TORCH_PILL, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_TORCH_STYLE, Kind.INTEGER);
        types.put(ModuleSettings.KEY_PRIVACY, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_PRIVACY_LOCATION, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_PRIVACY_IN_APP, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_OTP_CARD, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_OTP_AUTO_COPY, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_THIRD_PARTY_CALLS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_INCOMING_CALL_CARDS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_SCREEN_RECORDING_CARD, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_APPS_LISTED, Kind.STRING_SET);
        types.put(ModuleSettings.KEY_APPS_ONLY_LISTED, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_AMBIENT_GLOW, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_GLOW_MUSIC_ONLY, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_GLOW_ALBUM, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_GLOW_FOLLOW_THEME, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_GLOW_STRENGTH, Kind.INTEGER);
        types.put(ModuleSettings.KEY_GLOW_MOTION, Kind.INTEGER);
        types.put(ModuleSettings.KEY_GLOW_COLOUR, Kind.INTEGER);
        types.put(ModuleSettings.KEY_MATERIAL_STYLE, Kind.INTEGER);
        types.put(ModuleSettings.KEY_CUSTOM_CARD_ROUNDNESS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_CARD_CORNER_RADIUS_DP, Kind.INTEGER);
        types.put(ModuleSettings.KEY_STOCK_CHARGING_ANIMATION, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_WIDE_CHARGING_POPUP, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_CONCURRENT_RECORDING_INPUT, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_CHARGING_INFO, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_CHARGING_STATS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_EVENT_HEADSET, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_HEADSET_STAY, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_HOTSPOT_CARD, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_UNLOCK_NOTICE, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_PEEK_PROGRESS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_PEEK_PULL_BUTTONS, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_PROGRESS_FOREGROUND, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_PROGRESS_ANY, Kind.BOOLEAN);
        types.put(ModuleSettings.KEY_RULES_CUSTOM, Kind.STRING);
        types.put(ModuleSettings.KEY_RULES_DISABLED, Kind.STRING_SET);
        types.put(ModuleSettings.KEY_POPUP_SECONDS, Kind.INTEGER);
        return Collections.unmodifiableMap(types);
    }

    private SettingsBackup() {}

    static byte[] encode(SharedPreferences prefs) throws JSONException, IOException {
        JSONObject values = new JSONObject();
        Map<String, ?> snapshot = prefs.getAll();
        for (String key : new TreeSet<>(snapshot.keySet())) {
            if (!TYPES.containsKey(key)) continue;
            Object value = snapshot.get(key);
            if (value instanceof Set<?>) {
                JSONArray list = new JSONArray();
                for (Object member : (Set<?>) value) {
                    if (!(member instanceof String)) throw new JSONException("Invalid string set");
                    list.put(member);
                }
                values.put(key, list);
            } else {
                values.put(key, value);
            }
        }
        byte[] bytes = new JSONObject().put("format", FORMAT).put("version", 1)
                .put("settings", values).toString(2).getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new IOException("Backup too large");
        return bytes;
    }

    static Map<String, Object> decode(InputStream input) throws IOException, JSONException {
        byte[] bytes = input.readNBytes(MAX_BYTES + 1);
        if (bytes.length > MAX_BYTES) throw new IOException("Backup too large");
        JSONTokener tokener = new JSONTokener(new String(bytes, StandardCharsets.UTF_8));
        Object root = tokener.nextValue();
        if (!(root instanceof JSONObject) || tokener.nextClean() != 0) throw new JSONException("Invalid backup");
        JSONObject document = (JSONObject) root;
        if (!FORMAT.equals(document.opt("format")) || !Integer.valueOf(1).equals(document.opt("version"))) {
            throw new JSONException("Unsupported backup format");
        }
        JSONObject values = document.getJSONObject("settings");
        Map<String, Object> result = new LinkedHashMap<>();
        Iterator<String> keys = values.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Kind kind = TYPES.get(key);
            if (kind == null) throw new JSONException("Unknown preference: " + key);
            Object value = values.get(key);
            switch (kind) {
                case BOOLEAN:
                    if (!(value instanceof Boolean)) throw new JSONException("Expected boolean: " + key);
                    break;
                case INTEGER:
                    if (!(value instanceof Integer) && !(value instanceof Long)) throw new JSONException("Expected integer: " + key);
                    long number = ((Number) value).longValue();
                    if (number < Integer.MIN_VALUE || number > Integer.MAX_VALUE) throw new JSONException("Integer out of range");
                    value = (int) number;
                    break;
                case STRING:
                    if (!(value instanceof String)) throw new JSONException("Expected string: " + key);
                    if (ModuleSettings.KEY_RULES_CUSTOM.equals(key)) {
                        new JSONObject((String) value);
                        if (UserRules.parse((String) value).ruleIds().size() > dev.android.dynamicisland.island.rules.RuleDictionary.MAX_RULES)
                            throw new JSONException("Too many rules");
                    }
                    break;
                case STRING_SET:
                    if (!(value instanceof JSONArray)) throw new JSONException("Expected array: " + key);
                    JSONArray array = (JSONArray) value;
                    Set<String> set = new LinkedHashSet<>();
                    for (int i = 0; i < array.length(); i++) {
                        Object member = array.get(i);
                        if (!(member instanceof String)) throw new JSONException("Expected string array: " + key);
                        set.add((String) member);
                    }
                    value = set;
                    break;
            }
            result.put(key, value);
        }
        return result;
    }

    /** Restore defaults for missing settings, while leaving unrelated application state alone. */
    @SuppressWarnings("unchecked")
    static boolean restore(SharedPreferences prefs, Map<String, Object> values) {
        SharedPreferences.Editor edit = prefs.edit();
        for (String key : TYPES.keySet()) edit.remove(key);
        edit.remove(ModuleSettings.KEY_PILL_PREVIEW_UNTIL);
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            switch (TYPES.get(key)) {
                case BOOLEAN: edit.putBoolean(key, (Boolean) value); break;
                case INTEGER: edit.putInt(key, (Integer) value); break;
                case STRING: edit.putString(key, (String) value); break;
                case STRING_SET: edit.putStringSet(key, (Set<String>) value); break;
            }
        }
        return edit.commit();
    }
}
