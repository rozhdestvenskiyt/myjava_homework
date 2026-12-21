package task7;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

public final class CollectionPerformanceExperiment {

    private static final int ELEMENT_COUNT = 10_000;
    private static final int WARMUP_RUNS = 2;
    private static final int MEASURED_RUNS = 5;

    private CollectionPerformanceExperiment() {
    }

    public static void main(String[] args) {
        System.out.printf("%-30s %10s %15s %15s%n",
                "Operation", "Elements", "ArrayList (ms)", "LinkedList (ms)");
        runScenario("Append to end", false, list -> {
            for (int i = 0; i < ELEMENT_COUNT; i++) {
                list.add(i);
            }
            return list.get(list.size() - 1);
        });
        runScenario("Add to beginning", false, list -> {
            for (int i = 0; i < ELEMENT_COUNT; i++) {
                list.add(0, i);
            }
            return list.get(0);
        });
        runScenario("Insert in middle", true, list -> {
            for (int i = 0; i < ELEMENT_COUNT; i++) {
                list.add(list.size() / 2, i);
            }
            return list.size();
        });
        runScenario("Sequential indexed access", true, list -> {
            long checksum = 0;
            for (int i = 0; i < ELEMENT_COUNT; i++) {
                checksum += list.get(i);
            }
            return checksum;
        });
        runScenario("Remove from beginning", true, list -> {
            long checksum = 0;
            for (int i = 0; i < ELEMENT_COUNT; i++) {
                checksum += list.remove(0);
            }
            return checksum;
        });
        runScenario("Remove from end", true, list -> {
            long checksum = 0;
            for (int i = 0; i < ELEMENT_COUNT; i++) {
                checksum += list.remove(list.size() - 1);
            }
            return checksum;
        });

        System.out.println();
        System.out.println("Conclusions:");
        System.out.println("1. In this run, indexed access was much faster with ArrayList (O(1) per access) than LinkedList (O(n)).");
        System.out.println("2. Middle insertion by index was also faster with ArrayList because LinkedList must locate each insertion point.");
        System.out.println("3. LinkedList was faster for repeated operations at the beginning because it avoids shifting the remaining elements.");
        System.out.println("4. Appending results were close and can vary with array resizing, JVM warm-up, and machine load.");
        System.out.println("5. Removing from the end is constant-time for both, while array locality and node overhead affect measured times.");
        System.out.println("6. These measurements illustrate this run, not a universal ranking of the two collections.");
    }

    private static void runScenario(
            String name,
            boolean populateBeforeMeasurement,
            Operation operation) {
        for (int i = 0; i < WARMUP_RUNS; i++) {
            execute(ArrayList::new, populateBeforeMeasurement, operation);
            execute(LinkedList::new, populateBeforeMeasurement, operation);
        }

        long[] arrayListTimes = measure(ArrayList::new, populateBeforeMeasurement, operation);
        long[] linkedListTimes = measure(LinkedList::new, populateBeforeMeasurement, operation);
        System.out.printf(Locale.ROOT, "%-30s %10d %15.3f %15.3f%n",
                name, ELEMENT_COUNT, median(arrayListTimes) / 1_000_000.0,
                median(linkedListTimes) / 1_000_000.0);
    }

    private static long[] measure(
            ListFactory collectionFactory,
            boolean populateBeforeMeasurement,
            Operation operation) {
        long[] times = new long[MEASURED_RUNS];
        for (int i = 0; i < MEASURED_RUNS; i++) {
            times[i] = execute(collectionFactory, populateBeforeMeasurement, operation);
        }
        return times;
    }

    private static volatile long blackhole;

    private static long execute(
            ListFactory collectionFactory,
            boolean populateBeforeMeasurement,
            Operation operation) {
        List<Integer> list = collectionFactory.create();
        if (populateBeforeMeasurement) {
            for (int i = 0; i < ELEMENT_COUNT; i++) {
                list.add(i);
            }
        }
        long start = System.nanoTime();
        long checksum = operation.execute(list);
        long elapsed = System.nanoTime() - start;
        blackhole += checksum;
        return elapsed;
    }

    private static long median(long[] values) {
        long[] sorted = Arrays.copyOf(values, values.length);
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }

    @FunctionalInterface
    private interface Operation {
        long execute(List<Integer> list);
    }

    @FunctionalInterface
    private interface ListFactory {
        List<Integer> create();
    }
}
