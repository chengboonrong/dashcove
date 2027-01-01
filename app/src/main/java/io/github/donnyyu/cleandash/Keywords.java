package io.github.donnyyu.cleandash;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Pattern;

/** Matches an app's name against a tile's keywords. Plain Java, so it is unit tested on the JVM. */
final class Keywords {
    static final String[] NONE = {};
    static final String[] RADIO = {"radio", "fm", "收音机", "收音機"};
    /** Apps that show CarPlay or Android Auto on the head unit. Makers ship the same few under many names. */
    static final String[] PHONE = {"carplay", "car play", "android auto", "androidauto", "zlink", "tlink", "speedplay",
            "autolink", "phonelink", "phone link", "carautoplay", "teyeslink", "teyes link", "autokit", "carletter",
            "carlink", "car link", "carbit", "carbitlink", "easyconn", "headunit reloaded", "headunit revived",
            "open headunit", "手机互联", "手機互聯"};
    static final String[] SOUND = {"eq", "equalizer", "equaliser", "dsp", "均衡器", "等化器", "音效"};
    static final String[] NAVIGATION = {"waze", "maps", "navigation", "navi", "导航", "導航", "高德地图", "高德地圖",
            "百度地图", "百度地圖", "腾讯地图", "騰訊地圖"};
    static final String[] MUSIC = {"music", "spotify", "音乐", "音樂"};

    private static final Pattern SEPARATORS = Pattern.compile("[^\\p{L}\\p{N}]+");
    private static final Pattern VERSION = Pattern.compile("(?<=\\p{L})\\p{N}+( |(?=[\\u4e00-\\u9fff]))");
    /** A name next to Chinese text is still a word ("无线CarPlay"). Short ones are not: "喜马拉雅FM" is no radio. */
    private static final Pattern SCRIPTS = Pattern.compile(
            "(?<=[\\u4e00-\\u9fff])(?=[a-z]{4})|(?<=[a-z]{4})(?=[\\u4e00-\\u9fff])");
    /** An app's settings page, or a transmitter that sends FM instead of playing it. */
    private static final Pattern EXTRA = Pattern.compile(
            "(?i)设置|設定|設置|发射|發射|(?<![a-z])(settings?|transmitter)(?![a-z])");
    /** An editor for music or sound, and Android's navigation bar. */
    private static final Pattern TOOL = Pattern.compile("剪辑|剪輯|导航栏|導航列|導航欄");
    /** Other ways to show a phone. Such an app fits only when it also names CarPlay or Android Auto. */
    private static final Pattern OTHER_LINK = Pattern.compile("(?i)hi[ -]?car|car[ -]?life|dlna");
    private static final String[] LINK = {"carplay", "car play", "android auto", "androidauto"};
    /** The phone's own music, and "Navi", a factory shortcut to some other map app. A real app comes first. */
    private static final Pattern STAND_IN = Pattern.compile(
            "(?i)^navi$|蓝牙|藍牙|藍芽|(?<![a-z])(bt|bluetooth)(?![a-z])");

    private Keywords() {}

    /** Every app whose name fits. Whole words come first, then Chinese words inside a longer name. */
    static <T> List<T> find(List<T> apps, Function<T, String> name, String[] keywords) {
        List<T> found = new ArrayList<>();
        List<T> inside = new ArrayList<>();
        List<T> last = new ArrayList<>();
        for (T app : apps) {
            String label = name.apply(app);
            if (label == null || TOOL.matcher(label).find()) continue;
            String plain = EXTRA.matcher(label).replaceAll(" ");
            // A settings page is not the app itself. For sound it is.
            if (keywords != SOUND && !plain.equals(label)) continue;
            if (keywords == PHONE && OTHER_LINK.matcher(label).find() && !matches(plain, LINK)) continue;
            boolean whole = matches(plain, keywords);
            if (!whole && !contains(plain, keywords)) continue;
            (STAND_IN.matcher(label).find() ? last : whole ? found : inside).add(app);
        }
        found.addAll(inside);
        found.addAll(last);
        return found;
    }

    /**
     * True when the label holds one of the keywords as a whole word ("FM Radio" matches "radio", "Frequency"
     * does not match "eq"). A keyword with a space ("android auto") matches as a phrase, and a version number
     * may follow ("ZLink5").
     */
    static boolean matches(CharSequence label, String[] keywords) {
        if (label == null || keywords.length == 0) return false;
        String words = SEPARATORS.matcher(" " + label.toString().toLowerCase(Locale.ROOT) + " ").replaceAll(" ");
        words = SCRIPTS.matcher(VERSION.matcher(words).replaceAll(" ")).replaceAll(" ");
        for (String keyword : keywords) {
            if (words.contains(" " + keyword + " ")) return true;
        }
        return false;
    }

    /** Chinese names run words together ("车载收音机"). */
    private static boolean contains(String label, String[] keywords) {
        for (String keyword : keywords) {
            if (keyword.charAt(0) >= '\u4e00' && label.contains(keyword)) return true;
        }
        return false;
    }
}
