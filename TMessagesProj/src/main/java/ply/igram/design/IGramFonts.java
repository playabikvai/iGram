/*
 * iGram — Telegram-iOS design for Android. GPL-3.0 (see LICENSE).
 *
 * iOS uses SF Pro, which may not be redistributed. iGram bundles Inter (SIL Open Font License 1.1,
 * https://rsms.me/inter, assets/fonts/inter_OFL.txt), the closest open SF-like grotesque.
 * Glyphs Inter lacks (Persian/Arabic, CJK, emoji) fall back to the system fonts as before.
 */
package ply.igram.design;

import android.graphics.Typeface;

import org.telegram.messenger.ApplicationLoader;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

public final class IGramFonts {

    public static final String REGULAR = "fonts/inter_regular.ttf";
    public static final String ITALIC = "fonts/inter_italic.ttf";
    public static final String MEDIUM = "fonts/inter_medium.ttf";
    public static final String SEMIBOLD = "fonts/inter_semibold.ttf";
    public static final String SEMIBOLD_ITALIC = "fonts/inter_semibolditalic.ttf";
    public static final String BOLD = "fonts/inter_bold.ttf";
    public static final String EXTRABOLD = "fonts/inter_extrabold.ttf";

    private static boolean installed;

    private IGramFonts() {
    }

    public static boolean isEnabled() {
        try {
            return ApplicationLoader.applicationContext == null
                    || ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", 0).getBoolean("igram_inter_font", true);
        } catch (Throwable e) {
            return true;
        }
    }

    /** The Inter file that replaces one of Telegram's Roboto assets, or null to keep it. */
    public static String mapAsset(String assetPath) {
        if (assetPath == null || !isEnabled()) {
            return null;
        }
        switch (assetPath) {
            case "fonts/rregular.ttf":
                return REGULAR;
            case "fonts/ritalic.ttf":
                return ITALIC;
            case "fonts/rmedium.ttf":
                return SEMIBOLD; // iOS titles and names are semibold
            case "fonts/rmediumitalic.ttf":
                return SEMIBOLD_ITALIC;
            case "fonts/rextrabold.ttf":
                return EXTRABOLD;
        }
        return null;
    }

    public static Typeface load(String assetPath) {
        return Typeface.createFromAsset(ApplicationLoader.applicationContext.getAssets(), assetPath);
    }

    /**
     * Makes Inter the default sans-serif of the process, so every Paint and TextView without an explicit
     * typeface draws with it. Done once, before any UI; every step is optional and falls back silently.
     */
    public static void installAsDefault() {
        if (installed || !isEnabled()) {
            return;
        }
        installed = true;
        final Typeface regular;
        final Typeface bold;
        try {
            regular = load(REGULAR);
            bold = load(BOLD);
        } catch (Throwable e) {
            return;
        }
        setStatic("DEFAULT", regular);
        setStatic("SANS_SERIF", regular);
        setStatic("DEFAULT_BOLD", bold);
        try {
            final Field defaults = Typeface.class.getDeclaredField("sDefaults");
            defaults.setAccessible(true);
            final Object value = defaults.get(null);
            if (value instanceof Typeface[]) {
                final Typeface[] arr = (Typeface[]) value;
                if (arr.length >= 2) {
                    arr[Typeface.NORMAL] = regular;
                    arr[Typeface.BOLD] = bold;
                }
            }
        } catch (Throwable ignore) {
        }
        try {
            final Method setDefault = Typeface.class.getDeclaredMethod("setDefault", Typeface.class);
            setDefault.setAccessible(true);
            setDefault.invoke(null, regular);
        } catch (Throwable ignore) {
        }
        try {
            final Field map = Typeface.class.getDeclaredField("sSystemFontMap");
            map.setAccessible(true);
            final Object value = map.get(null);
            if (value instanceof Map) {
                //noinspection unchecked
                ((Map<String, Typeface>) value).put("sans-serif", regular);
            }
        } catch (Throwable ignore) {
        }
    }

    private static void setStatic(String name, Typeface typeface) {
        try {
            final Field field = Typeface.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, typeface);
        } catch (Throwable ignore) {
        }
    }
}
