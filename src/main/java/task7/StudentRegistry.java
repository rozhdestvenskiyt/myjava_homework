package task7;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.TreeMap;

public final class StudentRegistry {

    private StudentRegistry() {
    }

    public static Map<Integer, Student> createHashMap(Collection<Student> students) {
        Objects.requireNonNull(students, "students cannot be null");
        Map<Integer, Student> result = new HashMap<>();
        for (Student student : students) {
            Objects.requireNonNull(student, "student cannot be null");
            if (result.putIfAbsent(student.id(), student) != null) {
                throw new IllegalArgumentException("Duplicate student id: " + student.id());
            }
        }
        return result;
    }

    public static NavigableMap<Integer, Student> createDescendingTreeMap(
            Collection<Student> students) {
        Objects.requireNonNull(students, "students cannot be null");
        NavigableMap<Integer, Student> result = new TreeMap<>(Comparator.reverseOrder());
        for (Student student : students) {
            Objects.requireNonNull(student, "student cannot be null");
            if (result.putIfAbsent(student.id(), student) != null) {
                throw new IllegalArgumentException("Duplicate student id: " + student.id());
            }
        }
        return result;
    }

    public static List<Student> findStudentsByGradeRange(
            Map<Integer, Student> students, double minGrade, double maxGrade) {
        validateGrade(minGrade);
        validateGrade(maxGrade);
        if (minGrade > maxGrade) {
            throw new IllegalArgumentException("Minimum grade cannot exceed maximum grade");
        }

        List<Student> result = new ArrayList<>();
        for (Student student : Objects.requireNonNull(students, "students cannot be null").values()) {
            if (student.grade() >= minGrade && student.grade() <= maxGrade) {
                result.add(student);
            }
        }
        return result;
    }

    public static List<Student> getTopNStudentsById(NavigableMap<Integer, Student> students, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n cannot be negative");
        }
        Objects.requireNonNull(students, "students cannot be null");

        List<Student> result = new ArrayList<>();
        if (n == 0) {
            return result;
        }

        for (Student student : students.values()) {
            if (result.size() == n) {
                break;
            }
            result.add(student);
        }
        return result;
    }

    private static void validateGrade(double grade) {
        if (!Double.isFinite(grade) || grade < 0.0 || grade > 10.0) {
            throw new IllegalArgumentException("Grade bounds must be between 0.0 and 10.0");
        }
    }
}
