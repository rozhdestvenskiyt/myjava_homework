package task11.dataservice.event;

import java.util.Objects;
import java.util.Optional;

public record DataEvent(DataOperation operation, String key, Optional<String> value) {
    public DataEvent {
        Objects.requireNonNull(operation, "operation");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        if (operation == DataOperation.SAVED && value.isEmpty()) {
            throw new IllegalArgumentException("SAVED event must contain value");
        }
        if (operation == DataOperation.DELETED && value.isPresent()) {
            throw new IllegalArgumentException("DELETED event must contain empty value");
        }
    }
}
