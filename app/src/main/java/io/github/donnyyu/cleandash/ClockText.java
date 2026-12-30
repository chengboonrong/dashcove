package io.github.donnyyu.cleandash;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** UI-thread formatters. A timezone change must also update the local calendar day. */
final class ClockText {
    private final SimpleDateFormat time = new SimpleDateFormat("HH:mm", Locale.US);
    private final SimpleDateFormat date;

    ClockText(Locale language) {
        date = "zh".equals(language.getLanguage())
                ? new SimpleDateFormat("M月d日 EEEE", Locale.SIMPLIFIED_CHINESE)
                : new SimpleDateFormat("EEE, d MMM", Locale.ENGLISH);
    }

    String time(Date now, TimeZone zone) {
        time.setTimeZone(zone);
        return time.format(now);
    }

    String date(Date now, TimeZone zone) {
        date.setTimeZone(zone);
        return date.format(now);
    }
}
