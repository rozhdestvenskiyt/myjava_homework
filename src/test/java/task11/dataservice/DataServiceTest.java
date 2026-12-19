package task11.dataservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import task11.dataservice.api.DataService;
import task11.dataservice.cache.CachePolicies;
import task11.dataservice.cache.CachingDataServiceDecorator;
import task11.dataservice.core.InMemoryDataService;
import task11.dataservice.decorator.DataServiceDecorator;
import task11.dataservice.decorator.LoggingDataServiceDecorator;
import task11.dataservice.decorator.MetricsDataServiceDecorator;
import task11.dataservice.decorator.ValidationDataServiceDecorator;
import task11.dataservice.event.DataEvent;
import task11.dataservice.event.DataOperation;
import task11.dataservice.event.ObservableDataServiceDecorator;
import task11.dataservice.event.DataServiceListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataServiceTest {
    @Test
    void dataEventRejectsNullFieldsAndInvalidValueCombination() {
        assertThrows(NullPointerException.class,
                () -> new DataEvent(null, "key", Optional.empty()));
        assertThrows(NullPointerException.class,
                () -> new DataEvent(DataOperation.SAVED, null, Optional.of("value")));
        assertThrows(NullPointerException.class,
                () -> new DataEvent(DataOperation.SAVED, "key", null));
        assertThrows(IllegalArgumentException.class,
                () -> new DataEvent(DataOperation.SAVED, "key", Optional.empty()));
        assertThrows(IllegalArgumentException.class,
                () -> new DataEvent(DataOperation.DELETED, "key", Optional.of("value")));
    }

    @Test
    void baseServiceSaveReplaceFindAndDeleteValues() {
        InMemoryDataService service = new InMemoryDataService();

        assertEquals(Optional.empty(), service.findDataByKey("missing"));
        service.saveData("key", "old");
        service.saveData("key", "new");
        assertEquals(Optional.of("new"), service.findDataByKey("key"));
        assertTrue(service.deleteData("key"));
        assertFalse(service.deleteData("key"));
        assertEquals(Optional.empty(), service.findDataByKey("key"));
    }

    @Test
    void baseServiceAndDecoratorRejectNullDependencies() {
        InMemoryDataService service = new InMemoryDataService();
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData("key", null));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
        assertThrows(NullPointerException.class, () -> new ValidationDataServiceDecorator(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "  \t"})
    void validationRejectsBlankKeysAndDoesNotCallDelegate(String key) {
        CountingService delegate = new CountingService();
        ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

        assertThrows(IllegalArgumentException.class, () -> service.findDataByKey(key));
        assertThrows(IllegalArgumentException.class, () -> service.saveData(key, "value"));
        assertThrows(IllegalArgumentException.class, () -> service.deleteData(key));
        assertEquals(0, delegate.findCalls);
        assertEquals(0, delegate.saveCalls);
        assertEquals(0, delegate.deleteCalls);
    }

    @Test
    void validationRejectsNullAndLengthAndAllows1000Characters() {
        CountingService delegate = new CountingService();
        ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData("key", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.saveData("key", "a".repeat(1001)));
        service.saveData("key", "a".repeat(1000));
        assertEquals(1, delegate.saveCalls);
    }

    @Test
    void cachingUsesMissAndHitAndUpdatesAndInvalidatesCache() {
        InMemoryDataService storage = new InMemoryDataService();
        storage.saveData("key", "direct");
        CountingService delegate = new CountingService();
        delegate.saveData("key", "direct");
        CachingDataServiceDecorator cache =
                new CachingDataServiceDecorator(delegate, CachePolicies.presentResultsOnly());

        assertEquals(Optional.of("direct"), cache.findDataByKey("key"));
        assertEquals(Optional.of("direct"), cache.findDataByKey("key"));
        assertEquals(1, delegate.findCalls);

        cache.saveData("key", "updated");
        assertEquals(Optional.of("updated"), cache.findDataByKey("key"));
        assertEquals(1, delegate.findCalls);

        assertTrue(cache.deleteData("key"));
        assertEquals(Optional.empty(), cache.findDataByKey("key"));
        assertEquals(2, delegate.findCalls);
    }

    @Test
    void presentOnlyAndAllResultsCacheDifferentEmptyResults() {
        CountingService delegate = new CountingService();
        CachingDataServiceDecorator present =
                new CachingDataServiceDecorator(delegate, CachePolicies.presentResultsOnly());
        assertEquals(Optional.empty(), present.findDataByKey("missing"));
        assertEquals(Optional.empty(), present.findDataByKey("missing"));
        assertEquals(2, delegate.findCalls);

        delegate = new CountingService();
        CachingDataServiceDecorator all =
                new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
        assertEquals(Optional.empty(), all.findDataByKey("missing"));
        assertEquals(Optional.empty(), all.findDataByKey("missing"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void cacheKeepsPreviousValueWhenMutationThrows() {
        CountingService delegate = new CountingService();
        delegate.saveData("key", "old");
        CachingDataServiceDecorator cache =
                new CachingDataServiceDecorator(delegate, CachePolicies.presentResultsOnly());
        assertEquals(Optional.of("old"), cache.findDataByKey("key"));

        delegate.throwOnSave = new IllegalStateException("save failure");
        assertThrows(IllegalStateException.class,
                () -> cache.saveData("key", "new"));
        assertEquals(Optional.of("old"), cache.findDataByKey("key"));

        delegate.throwOnDelete = new IllegalStateException("delete failure");
        assertThrows(IllegalStateException.class,
                () -> cache.deleteData("key"));
        assertEquals(Optional.of("old"), cache.findDataByKey("key"));
    }

    @Test
    void loggingProducesExactMessagesForSuccessfulCalls() {
        InMemoryDataService storage = new InMemoryDataService();
        List<String> messages = new ArrayList<>();
        LoggingDataServiceDecorator service =
                new LoggingDataServiceDecorator(storage, messages::add);

        service.saveData("key", "value");
        service.findDataByKey("missing");
        assertTrue(service.deleteData("key"));

        assertEquals(List.of(
                "save key=key",
                "find key=missing found=false",
                "delete key=key deleted=true"),
                messages);
    }

    @Test
    void loggingDoesNotWriteWhenDelegateThrows() {
        List<String> messages = new ArrayList<>();
        CountingService delegate = new CountingService();
        delegate.throwOnFind = new IllegalStateException("find failure");
        LoggingDataServiceDecorator service =
                new LoggingDataServiceDecorator(delegate, messages::add);

        assertThrows(IllegalStateException.class,
                () -> service.findDataByKey("key"));
        assertTrue(messages.isEmpty());
    }

    @Test
    void metricsRecordSuccessAndExceptionWithExactOperationAndDuration() {
        CountingService delegate = new CountingService();
        long[] times = {10L, 25L};
        AtomicInteger timeIndex = new AtomicInteger();
        List<String> operations = new ArrayList<>();
        List<Long> durations = new ArrayList<>();
        MetricsDataServiceDecorator service =
                new MetricsDataServiceDecorator(delegate,
                        () -> times[timeIndex.getAndIncrement()],
                        (operation, elapsed) -> {
                            operations.add(operation);
                            durations.add(elapsed);
                        });

        service.saveData("key", "value");
        assertEquals(List.of("save"), operations);
        assertEquals(List.of(15L), durations);

        delegate.throwOnFind = new IllegalArgumentException("failure");
        times[0] = 100L;
        times[1] = 140L;
        timeIndex.set(0);
        assertThrows(IllegalArgumentException.class,
                () -> service.findDataByKey("key"));
        assertEquals(List.of("save", "find"), operations);
        assertEquals(List.of(15L, 40L), durations);
    }

    @Test
    void observableSubscriptionEventsAndSnapshotBehavior() {
        InMemoryDataService storage = new InMemoryDataService();
        ObservableDataServiceDecorator service =
                new ObservableDataServiceDecorator(storage);
        List<DataEvent> firstEvents = new ArrayList<>();
        List<DataEvent> secondEvents = new ArrayList<>();
        DataServiceListener first = firstEvents::add;
        DataServiceListener second = secondEvents::add;

        assertTrue(service.addListener(first));
        assertTrue(service.addListener(second));
        assertFalse(service.addListener(first));
        assertTrue(firstEvents.isEmpty());
        assertTrue(secondEvents.isEmpty());

        service.saveData("key", "value");
        assertEquals(DataOperation.SAVED, firstEvents.get(0).operation());
        assertEquals("key", firstEvents.get(0).key());
        assertEquals(Optional.of("value"), firstEvents.get(0).value());
        assertEquals(firstEvents, secondEvents);

        assertTrue(service.deleteData("key"));
        assertFalse(service.deleteData("missing"));
        assertEquals(DataOperation.DELETED,
                firstEvents.get(firstEvents.size() - 1).operation());
        assertEquals(Optional.empty(),
                firstEvents.get(firstEvents.size() - 1).value());

        assertTrue(service.removeListener(first));
        assertFalse(service.removeListener(first));
    }

    @Test
    void observableListenerCanMutateSubscriptionDuringCallback() {
        InMemoryDataService storage = new InMemoryDataService();
        ObservableDataServiceDecorator service =
                new ObservableDataServiceDecorator(storage);
        List<Integer> delivered = new ArrayList<>();
        DataServiceListener[] added = new DataServiceListener[1];

        service.addListener(event -> {
            delivered.add(1);
            if (added[0] != null) {
                service.removeListener(added[0]);
            }
        });
        added[0] = event -> delivered.add(2);
        service.addListener(added[0]);
        service.saveData("key", "value");
        assertEquals(List.of(1, 2), delivered);

        delivered.clear();
        service.saveData("key", "another");
        assertEquals(List.of(1), delivered);
    }

    @Test
    void integratedChainEnforcesValidationLoggingMetricsAndEvents() {
        InMemoryDataService storage = new InMemoryDataService();
        CachingDataServiceDecorator cached =
                new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly());
        ObservableDataServiceDecorator observable =
                new ObservableDataServiceDecorator(cached);
        List<String> messages = new ArrayList<>();
        List<String> operations = new ArrayList<>();
        List<DataEvent> events = new ArrayList<>();
        observable.addListener(events::add);

        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                () -> 100L,
                                (operation, elapsed) -> operations.add(operation)),
                        messages::add));

        service.saveData("key", "value");
        assertEquals(List.of("save key=key"), messages);
        assertEquals(List.of("save"), operations);
        assertEquals(1, events.size());

        int logCount = messages.size();
        int metricCount = operations.size();
        int eventCount = events.size();
        assertThrows(IllegalArgumentException.class,
                () -> service.saveData("key", " "));
        assertEquals(logCount, messages.size());
        assertEquals(metricCount, operations.size());
        assertEquals(eventCount, events.size());

        assertTrue(service.deleteData("key"));
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        assertEquals(2, events.size());
        assertEquals(DataOperation.DELETED, events.get(1).operation());
    }

    private static final class CountingService implements DataService {
        private final InMemoryDataService delegate = new InMemoryDataService();
        private int findCalls;
        private int saveCalls;
        private int deleteCalls;
        private RuntimeException throwOnFind;
        private RuntimeException throwOnSave;
        private RuntimeException throwOnDelete;

        @Override
        public Optional<String> findDataByKey(String key) {
            findCalls++;
            if (throwOnFind != null) {
                throw throwOnFind;
            }
            return delegate.findDataByKey(key);
        }

        @Override
        public void saveData(String key, String data) {
            saveCalls++;
            if (throwOnSave != null) {
                throw throwOnSave;
            }
            delegate.saveData(key, data);
        }

        @Override
        public boolean deleteData(String key) {
            deleteCalls++;
            if (throwOnDelete != null) {
                throw throwOnDelete;
            }
            return delegate.deleteData(key);
        }
    }
}
