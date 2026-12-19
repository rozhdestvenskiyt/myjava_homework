package task10;

import java.time.Instant;
import java.util.Objects;

public final class IncidentParser {
    private IncidentParser() {
    }

    public static Incident parse(String line) {
        Objects.requireNonNull(line, "line");

        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("Invalid incident format");
        }

        String id = fields[0].trim();
        String service = fields[1].trim();
        if (id.isEmpty() || service.isEmpty()) {
            throw new IllegalArgumentException("Invalid incident format");
        }

        try {
            Instant startedAt = Instant.parse(fields[2].trim());
            Instant resolvedAt = Instant.parse(fields[3].trim());
            if (resolvedAt.isBefore(startedAt)) {
                throw new IllegalArgumentException("resolvedAt must not be before startedAt");
            }
            return new Incident(id, service, startedAt, resolvedAt);
        } catch (RuntimeException exception) {
            if (exception instanceof IllegalArgumentException
                    && exception.getMessage() != null
                    && exception.getMessage().startsWith("resolvedAt")) {
                throw exception;
            }
            throw new IllegalArgumentException("Invalid instant format", exception);
        }
    }
}
