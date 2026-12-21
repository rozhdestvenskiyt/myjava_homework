package task11.dataservice.sink;

@FunctionalInterface
public interface MetricSink {
    void record(String operation, long elapsedNanos);
}
