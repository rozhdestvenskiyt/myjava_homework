package task11.dataservice.cache;

import java.util.Optional;

@FunctionalInterface
public interface CachePolicy {
    boolean shouldCache(String key, Optional<String> result);
}
