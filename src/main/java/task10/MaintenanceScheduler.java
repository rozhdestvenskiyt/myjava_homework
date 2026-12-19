package task10;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.zone.ZoneRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class MaintenanceScheduler {
    private final Clock clock;

    public MaintenanceScheduler(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public MaintenanceWindow nextWindow(
            LocalDate date,
            LocalTime localStart,
            Duration duration,
            ZoneId zone,
            OverlapPolicy policy) {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(localStart, "localStart");
        Objects.requireNonNull(duration, "duration");
        Objects.requireNonNull(zone, "zone");
        Objects.requireNonNull(policy, "policy");
        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("duration must be positive");
        }

        LocalDateTime localDateTime = LocalDateTime.of(date, localStart);
        ZoneRules rules = zone.getRules();
        List<java.time.ZoneOffset> validOffsets = rules.getValidOffsets(localDateTime);

        if (validOffsets.isEmpty()) {
            throw new DateTimeException("Local time falls into a daylight-saving gap");
        }

        ZonedDateTime zonedStart;
        if (validOffsets.size() == 1) {
            zonedStart = ZonedDateTime.ofStrict(
                    localDateTime,
                    validOffsets.get(0),
                    zone);
        } else {
            java.time.ZoneOffset offset = policy == OverlapPolicy.EARLIER
                    ? validOffsets.get(0)
                    : validOffsets.get(validOffsets.size() - 1);
            zonedStart = ZonedDateTime.ofStrict(localDateTime, offset, zone);
        }

        Instant start = zonedStart.toInstant();
        Instant end = start.plus(duration);
        return new MaintenanceWindow(start, end);
    }

    public List<MaintenanceWindow> upcomingWindows(
            int days,
            LocalTime localStart,
            Duration duration,
            ZoneId zone,
            OverlapPolicy policy) {
        if (days < 0) {
            throw new IllegalArgumentException("days must not be negative");
        }
        Objects.requireNonNull(localStart, "localStart");
        Objects.requireNonNull(duration, "duration");
        Objects.requireNonNull(zone, "zone");
        Objects.requireNonNull(policy, "policy");

        LocalDate firstDate = LocalDate.now(clock.withZone(zone));
        List<MaintenanceWindow> windows = new ArrayList<>(days);
        for (int offset = 0; offset < days; offset++) {
            windows.add(nextWindow(
                    firstDate.plusDays(offset),
                    localStart,
                    duration,
                    zone,
                    policy));
        }
        return windows;
    }
}
