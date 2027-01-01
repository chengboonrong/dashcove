package io.github.donnyyu.cleandash;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.time.Instant;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ClockTextTest {
    @Test
    public void chineseWeekdaysAnd24HourTimeOnEnglishDevice() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            ClockText clock = new ClockText(Locale.SIMPLIFIED_CHINESE);
            Date now = Date.from(Instant.parse("2026-12-29T09:21:00Z"));
            TimeZone malaysia = TimeZone.getTimeZone("Asia/Kuala_Lumpur");
            assertEquals("17:21", clock.time(now, malaysia));
            assertEquals("12月29日 星期二", clock.date(now, malaysia));
            String[] weekdays = {"二", "三", "四", "五", "六", "日", "一"};
            for (int day = 0; day < weekdays.length; day++) {
                Date next = Date.from(now.toInstant().plusSeconds(day * 86400L));
                assertEquals("星期" + weekdays[day], clock.date(next, malaysia).split(" ")[1]);
            }
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    public void traditionalChineseUnitsGetAChineseDate() {
        Date now = Date.from(Instant.parse("2026-12-29T09:21:00Z"));
        TimeZone taipei = TimeZone.getTimeZone("Asia/Taipei");
        for (String tag : new String[]{"zh-TW", "zh-Hant-HK", "zh-Hans-MY"}) {
            assertEquals(tag, "12月29日 星期二", new ClockText(Locale.forLanguageTag(tag)).date(now, taipei));
        }
    }

    @Test
    public void englishDateUsesLocalDayAnd24HourClock() {
        ClockText clock = new ClockText(Locale.ENGLISH);
        Date now = Date.from(Instant.parse("2026-12-31T16:03:00Z"));
        TimeZone malaysia = TimeZone.getTimeZone("Asia/Kuala_Lumpur");
        assertEquals("Thu, 31 Dec", clock.date(now, TimeZone.getTimeZone("UTC")));
        assertEquals("Fri, 1 Jan", clock.date(now, malaysia));
        assertEquals("00:03", clock.time(now, malaysia));
    }

    @Test
    public void sameFormatterFollowsZoneAndRollsOverAtMidnight() {
        ClockText clock = new ClockText(Locale.SIMPLIFIED_CHINESE);
        Date now = Date.from(Instant.parse("2026-12-31T16:03:00Z"));
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone malaysia = TimeZone.getTimeZone("Asia/Kuala_Lumpur");
        assertEquals("16:03", clock.time(now, utc));
        assertEquals("12月31日 星期四", clock.date(now, utc));
        assertEquals("00:03", clock.time(now, malaysia));
        assertEquals("1月1日 星期五", clock.date(now, malaysia));
    }
}
