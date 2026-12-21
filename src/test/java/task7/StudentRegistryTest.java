package task7;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentRegistryTest {

    private final Student alice = new Student(4, "Alice", 8.0);
    private final Student bob = new Student(2, "Bob", 5.0);
    private final Student clara = new Student(7, "Clara", 10.0);

    @Test
    void studentIsImmutableValueWithValidation() {
        assertEquals(new Student(4, "Alice", 8.0), alice);
        assertEquals(alice.hashCode(), new Student(4, "Alice", 8.0).hashCode());
        assertThrows(IllegalArgumentException.class, () -> new Student(0, "A", 5.0));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, " ", 5.0));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "A", 10.1));
    }

    @Test
    void createsMapsWithStudentIdsAndDescendingTreeOrder() {
        List<Student> students = List.of(alice, bob, clara);

        Map<Integer, Student> hashMap = StudentRegistry.createHashMap(students);
        NavigableMap<Integer, Student> treeMap =
                StudentRegistry.createDescendingTreeMap(students);

        assertEquals(Map.of(4, alice, 2, bob, 7, clara), hashMap);
        assertEquals(List.of(7, 4, 2), new ArrayList<>(treeMap.navigableKeySet()));
    }

    @Test
    void gradeRangeIncludesBothBoundsWithoutChangingInput() {
        Map<Integer, Student> students = new HashMap<>();
        students.put(alice.id(), alice);
        students.put(bob.id(), bob);
        students.put(clara.id(), clara);

        List<Student> result =
                StudentRegistry.findStudentsByGradeRange(students, 5.0, 8.0);

        assertEquals(Set.of(alice, bob), Set.copyOf(result));
        assertEquals(3, students.size());
        result.add(clara);
        assertEquals(3, result.size());
    }

    @Test
    void gradeRangeHandlesEmptyMapAndInvalidBounds() {
        assertTrue(StudentRegistry.findStudentsByGradeRange(Map.of(), 0.0, 10.0).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(Map.of(), 8.0, 2.0));
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(Map.of(), -0.1, 2.0));
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(Map.of(), 0.0, Double.NaN));
    }

    @Test
    void topNReturnsDescendingIdsAndDoesNotChangeInput() {
        NavigableMap<Integer, Student> students =
                StudentRegistry.createDescendingTreeMap(List.of(alice, bob, clara));

        List<Student> result = StudentRegistry.getTopNStudentsById(students, 2);

        assertEquals(List.of(clara, alice), result);
        result.add(bob);
        assertEquals(3, students.size());
    }

    @Test
    void topNHandlesZeroExcessiveAndNegativeCounts() {
        NavigableMap<Integer, Student> students =
                StudentRegistry.createDescendingTreeMap(List.of(alice, bob));

        assertTrue(StudentRegistry.getTopNStudentsById(students, 0).isEmpty());
        assertEquals(List.of(alice, bob), StudentRegistry.getTopNStudentsById(students, 5));
        assertTrue(StudentRegistry.getTopNStudentsById(new java.util.TreeMap<>(), 1).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.getTopNStudentsById(students, -1));
    }
}
