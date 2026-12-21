package task11.dataservice.decorator;

import task11.dataservice.api.DataService;

import java.util.Optional;

public final class ValidationDataServiceDecorator extends DataServiceDecorator {
    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        validateKey(key);
        return super.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        validateKey(key);
        validateData(data);
        super.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        validateKey(key);
        return super.deleteData(key);
    }

    private void validateKey(String key) {
        if (key == null) {
            throw new NullPointerException("key");
        }
        if (key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
    }

    private void validateData(String data) {
        if (data == null) {
            throw new NullPointerException("data");
        }
        if (data.isBlank()) {
            throw new IllegalArgumentException("data must not be blank");
        }
        if (data.length() > 1000) {
            throw new IllegalArgumentException("data length must not exceed 1000 characters");
        }
    }
}
