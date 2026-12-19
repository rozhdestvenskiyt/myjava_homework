package task11.dataservice.sink;

@FunctionalInterface
public interface LogSink {
    void log(String message);
}
