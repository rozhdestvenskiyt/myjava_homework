package task7;

public record Student(int id, String name, double grade) {

    public Student {
        if (id <= 0) {
            throw new IllegalArgumentException("Student id must be positive");
        }
        if (name == null) {
            throw new NullPointerException("Student name cannot be null");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be blank");
        }
        if (!Double.isFinite(grade) || grade < 0.0 || grade > 10.0) {
            throw new IllegalArgumentException("Grade must be between 0.0 and 10.0");
        }
    }
}
