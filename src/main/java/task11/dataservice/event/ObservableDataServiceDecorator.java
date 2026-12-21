package task11.dataservice.event;

import task11.dataservice.api.DataService;
import task11.dataservice.decorator.DataServiceDecorator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ObservableDataServiceDecorator extends DataServiceDecorator {
    private final List<DataServiceListener> listeners = new ArrayList<>();

    public ObservableDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    public boolean addListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "listener");
        if (listeners.contains(listener)) {
            return false;
        }
        listeners.add(listener);
        return true;
    }

    public boolean removeListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "listener");
        return listeners.remove(listener);
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);
        DataEvent event = new DataEvent(DataOperation.SAVED, key,
                Optional.of(data));
        notifyListeners(event);
    }

    @Override
    public boolean deleteData(String key) {
        boolean deleted = delegate.deleteData(key);
        if (deleted) {
            notifyListeners(new DataEvent(DataOperation.DELETED, key,
                    Optional.empty()));
        }
        return deleted;
    }

    private void notifyListeners(DataEvent event) {
        for (DataServiceListener listener : List.copyOf(listeners)) {
            listener.onDataChanged(event);
        }
    }
}
