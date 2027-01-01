package io.github.donnyyu.cleandash;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class KeywordsTest {

    private static List<String> find(String[] keywords, String... names) {
        return Keywords.find(Arrays.asList(names), name -> name, keywords);
    }

    private static void fits(String[] keywords, String... names) {
        for (String name : names) assertEquals(name, Collections.singletonList(name), find(keywords, name));
    }

    private static void ignores(String[] keywords, String... names) {
        for (String name : names) assertEquals(name, Collections.emptyList(), find(keywords, name));
    }

    @Test
    public void matchesWholeWords() {
        assertTrue(Keywords.matches("FM Radio", new String[]{"radio"}));
        assertTrue(Keywords.matches("ZLink", new String[]{"carplay", "zlink"}));
        assertTrue(Keywords.matches("CarPlay-Wireless", new String[]{"carplay"}));
        assertTrue(Keywords.matches("EQ", new String[]{"eq"}));
    }

    @Test
    public void ignoresWordsInsideOtherWords() {
        ignores(Keywords.SOUND, "Frequency", "EQMac");
        ignores(Keywords.RADIO, "Radiology", "Farm", "Radios");
        ignores(Keywords.PHONE, "Automate", "Android Settings", "Audiomack", "Linkedin");
        ignores(Keywords.NAVIGATION, "Navigator Pro", "Mapsted", "Wazer");
        ignores(Keywords.MUSIC, "Musical", "Musicolet");
    }

    @Test
    public void matchesPhrases() {
        assertTrue(Keywords.matches("Android Auto", new String[]{"android auto"}));
        assertFalse(Keywords.matches("Android Settings", new String[]{"android auto"}));
    }

    @Test
    public void emptyInputsNeverMatch() {
        assertFalse(Keywords.matches(null, new String[]{"radio"}));
        assertFalse(Keywords.matches("Radio", Keywords.NONE));
        assertEquals(Collections.emptyList(), find(Keywords.RADIO, "", null));
        assertEquals(Collections.emptyList(), find(Keywords.NONE, "Radio", "收音机"));
    }

    @Test
    public void findsPhoneAppsAndTheirNumberedVersions() {
        fits(Keywords.PHONE, "CarPlay", "Car Play", "Android Auto", "AndroidAuto", "CarPlay/Auto", "ZLINK", "ZLINK5", "Tlink5", "Tlink 5",
                "SpeedPlay", "AutoLink", "PhoneLink", "Phone Link", "CarAutoPlay", "Teyes Link", "AutoKit",
                "Car Link 2.0", "CarLink", "CarbitLink", "Easyconn", "Headunit Reloaded", "Open Headunit",
                "手机互联", "手機互聯", "亿连手机互联", "无线CarPlay", "CarPlay互联",
                "无线ZLink5车机版", "ZLink5無線版", "CarPlay/HiCar", "ZLink CarPlay CarLife");
        ignores(Keywords.PHONE, "Phone", "CarLife", "HUAWEI HiCar", "电话", "手机投屏", "ZLink HiCar",
                "ZLink-CarLife", "ZLink DLNA", "ZLink Hi Car", "ZLink Car-Life", "HiCar手机互联", "CarLife手機互聯");
    }

    @Test
    public void findsChineseNamesAloneOrInsideALongerName() {
        fits(Keywords.RADIO, "收音机", "收音機", "车载收音机", "FM收音机", "收音机2");
        fits(Keywords.SOUND, "均衡器", "等化器", "音效", "DSP音效");
        fits(Keywords.NAVIGATION, "导航", "導航", "高德地图车机版", "百度地圖", "腾讯地图", "凯立德导航", "Navi");
        fits(Keywords.MUSIC, "音乐", "音樂", "QQ音乐", "网易云音乐", "音乐播放器");
    }

    @Test
    public void neverTakesASettingsPageTransmitterOrPodcastAppForTheRealOne() {
        ignores(Keywords.NAVIGATION, "导航设置", "導航設定", "導航設置", "Navigation Settings", "导航栏", "導航列");
        ignores(Keywords.MUSIC, "音乐剪辑", "音樂剪輯");
        ignores(Keywords.PHONE, "CarPlay设置", "Android Auto Settings", "ZLink5 Setting");
        ignores(Keywords.RADIO, "收音机设置", "喜马拉雅FM", "蜻蜓FM", "FM Transmitter", "FM 发射", "FM發射");
    }

    @Test
    public void forSoundTheSettingsPageIsTheApp() {
        fits(Keywords.SOUND, "音效设置", "音效設定", "音效設置", "均衡器设置", "EQ设置", "DSP Settings");
        ignores(Keywords.SOUND, "声音设置", "聲音設定", "Sound Settings", "设置", "Settings", "EQ剪辑", "DSP剪輯");
    }

    @Test
    public void bluetoothMusicComesAfterARealPlayer() {
        assertEquals(Arrays.asList("网易云音乐", "蓝牙音乐"), find(Keywords.MUSIC, "蓝牙音乐", "网易云音乐"));
        assertEquals(Arrays.asList("Music", "QQ音乐", "BT Music", "BT音乐", "藍牙音樂"),
                find(Keywords.MUSIC, "BT Music", "BT音乐", "Music", "QQ音乐", "藍牙音樂"));
        fits(Keywords.MUSIC, "蓝牙音乐", "BT Music", "Bluetooth Music");
    }

    @Test
    public void aPlainNaviShortcutComesAfterARealMapApp() {
        assertEquals(Arrays.asList("Organic Maps", "Yandex Navi", "凯立德导航", "Navi"),
                find(Keywords.NAVIGATION, "Navi", "Organic Maps", "Yandex Navi", "凯立德导航"));
    }

    @Test
    public void wholeWordsComeBeforeLongerChineseNames() {
        assertEquals(Arrays.asList("音乐", "QQ音乐", "音乐播放器"),
                find(Keywords.MUSIC, "QQ音乐", "地图", "音乐", "音乐播放器"));
        assertEquals(Arrays.asList("Radio", "收音机", "网络收音机"),
                find(Keywords.RADIO, "网络收音机", "Radio", "收音机"));
    }

    @Test
    public void separateCarPlayAndAndroidAutoIconsAreBothFound() {
        assertEquals(Arrays.asList("Android Auto", "CarPlay"),
                find(Keywords.PHONE, "Android Auto", "Calculator", "CarPlay", "Waze"));
    }
}
