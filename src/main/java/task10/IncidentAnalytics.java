package task10;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

public final class IncidentAnalytics {
    public Duration totalDowntime(List<Incident> incidents) {
        Objects.requireNonNull(incidents, "incidents");
        Duration total = Duration.ZERO;
        for (Incident incident : incidents) {
            Objects.requireNonNull(incident, "incident");
            total = total.plus(incident.duration());
        }
        return total;
    }

    public Duration averageDowntime(List<Incident> incidents) {
        Objects.requireNonNull(incidents, "incidents");
        if (incidents.isEmpty()) {
            return Duration.ZERO;
        }
        Duration total = totalDowntime(incidents);
        return total.dividedBy(incidents.size());
    }

    public Optional<Incident> longestIncident(List<Incident> incidents) {
        Objects.requireNonNull(incidents, "incidents");
        if (incidents.isEmpty()) {
            return Optional.empty();
        }

        Incident longest = null;
        for (Incident incident : incidents) {
            Objects.requireNonNull(incident, "incident");
            if (longest == null
                    || incident.duration().compareTo(longest.duration()) > 0
                    || (incident.duration().equals(longest.duration())
                    && incident.id().compareTo(longest.id()) < 0)) {
                longest = incident;
            }
        }
        return Optional.of(longest);
    }

    public Map<LocalDate, List<Incident>> groupByStartDate(
            List<Incident> incidents, ZoneId zone) {
        Objects.requireNonNull(incidents, "incidents");
        Objects.requireNonNull(zone, "zone");

        Map<LocalDate, List<Incident>> grouped = new TreeMap<>();
        for (Incident incident : incidents) {
            Objects.requireNonNull(incident, "incident");
            LocalDate date = LocalDate.ofInstant(incident.startedAt(), zone);
            grouped.computeIfAbsent(date, key -> new ArrayList<>()).add(incident);
        }

        Map<LocalDate, List<Incident>> result = new LinkedHashMap<>();
        for (Map.Entry<LocalDate, List<Incident>> entry : grouped.entrySet()) {
            List<Incident> sorted = new ArrayList<>(entry.getValue());
            sorted.sort(Comparator.comparing(Incident::id));
            result.put(entry.getKey(), sorted);
        }
        return result;
    }
}
