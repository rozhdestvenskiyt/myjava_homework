package task7;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomArrayListTest {

    @Test
    void newListIsEmpty() {
        CustomArrayList<Integer> list = new CustomArrayList<>();

        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    void addPreservesOrderAndExpandsBeyondDefaultCapacity() {
        CustomArrayList<Integer> list = new CustomArrayList<>();

        for (int i = 0; i < 25; i++) {
            list.add(i);
        }

        assertEquals(25, list.size());
        for (int i = 0; i < 25; i++) {
            assertEquals(i, list.get(i));
        }
        assertFalse(list.isEmpty());
    }

    @Test
    void getReturnsFirstMiddleAndLastElements() {
        CustomArrayList<String> list = listOf("first", "middle", "last");

        assertEquals("first", list.get(0));
        assertEquals("middle", list.get(1));
        assertEquals("last", list.get(2));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 3})
    void getRejectsIndexesOutsideList(int index) {
        CustomArrayList<Integer> list = listOf(10, 20, 30);

        assertThrows(IndexOutOfBoundsException.class, () -> list.get(index));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 3})
    void removeRejectsIndexesOutsideList(int index) {
        CustomArrayList<Integer> list = listOf(10, 20, 30);

        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(index));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void removeReturnsExpectedElementAndKeepsRemainingOrder(int index) {
        CustomArrayList<Integer> list = listOf(10, 20, 30);
        List<Integer> expectedRemaining = new ArrayList<>(List.of(10, 20, 30));
        Integer expectedRemoved = expectedRemaining.remove(index);

        assertEquals(expectedRemoved, list.remove(index));
        assertEquals(expectedRemaining, asList(list));
        assertEquals(2, list.size());
    }

    @Test
    void addRejectsNull() {
        CustomArrayList<Integer> list = new CustomArrayList<>();

        assertThrows(NullPointerException.class, () -> list.add(null));
    }

    @Test
    void iteratorTraversesInOrderAndThrowsWhenExhausted() {
        CustomArrayList<Integer> list = listOf(4, 5, 6);
        Iterator<Integer> iterator = list.iterator();
        List<Integer> actual = new ArrayList<>();
        while (iterator.hasNext()) {
            actual.add(iterator.next());
        }

        assertEquals(List.of(4, 5, 6), actual);
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    void zeroInitialCapacityCanGrow() {
        CustomArrayList<Integer> list = new CustomArrayList<>(0);

        list.add(7);
        assertEquals(1, list.size());
        assertEquals(7, list.get(0));
        list.add(8);

        assertEquals(List.of(7, 8), asList(list));
    }

    private static <E> CustomArrayList<E> listOf(E first, E second, E third) {
        CustomArrayList<E> list = new CustomArrayList<>();
        list.add(first);
        list.add(second);
        list.add(third);
        return list;
    }

    private static <E> List<E> asList(Iterable<E> iterable) {
        List<E> result = new ArrayList<>();
        for (E element : iterable) {
            result.add(element);
        }
        return result;
    }
}
