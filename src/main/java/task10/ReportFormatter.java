package task10;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Objects;

public final class ReportFormatter {
    private ReportFormatter() {
    }

    public static String formatWindow(
            MaintenanceWindow window,
            ZoneId zone,
            Locale locale) {
        Objects.requireNonNull(window, "window");
        Objects.requireNonNull(zone, "zone");
        Objects.requireNonNull(locale, "locale");

        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("dd.MM.uuuu HH:mm XXX ")
                .appendLiteral("(")
                .appendZoneRegionId()
                .appendLiteral(")")
                .toFormatter(locale);

        ZonedDateTime start = window.start().atZone(zone);
        ZonedDateTime end = window.end().atZone(zone);
        return formatter.format(start) + " — " + formatter.format(end);
    }
}
