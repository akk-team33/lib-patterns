package de.team33.patterns.streamable.galatea.publics;

import de.team33.patterns.arbitrary.mimas.Generator;
import de.team33.patterns.streamable.galatea.Streamable;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static java.util.function.Predicate.not;
import static org.junit.jupiter.api.Assertions.*;

class StreamableTest {

    private static final Generator GENERATOR = Generator.of(new SecureRandom());
    private static final List<String> EMPTY_LIST = List.of();

    private final List<String> origin = Stream.generate(GENERATOR::anyString)
                                              .limit(GENERATOR.anyInt(4, 8))
                                              .toList();
    private final List<String> other = Stream.generate(GENERATOR::anyString)
                                             .filter(not(origin::contains))
                                             .limit(GENERATOR.anyInt(4, 8))
                                             .toList();
    private final List<String> combined = Stream.concat(origin.stream(), other.stream())
                                                .toList();

    @Test
    final void of_Iterable() {
        assertEquals(origin, Streamable.by(origin::iterator).toList());
        assertEquals(origin, Streamable.by(origin).toList());
    }

    @Test
    final void isEmpty() {
        assertTrue(Streamable.empty().isEmpty());
        assertTrue(Streamable.by(EMPTY_LIST).isEmpty());
        assertEquals(EMPTY_LIST.isEmpty(), Streamable.by(EMPTY_LIST).isEmpty());
        assertFalse(Streamable.by(origin).isEmpty());
        assertEquals(origin.isEmpty(), Streamable.by(origin).isEmpty());
    }

    @Test
    final void containsAny() {
        assertTrue(Streamable.by(List.of(GENERATOR.anyString())).containsAny());
        assertTrue(Streamable.by(origin).containsAny());
        assertEquals(0 < origin.size(), Streamable.by(origin).containsAny());
        assertFalse(Streamable.by(EMPTY_LIST).containsAny());
        assertEquals(0 < EMPTY_LIST.size(), Streamable.by(EMPTY_LIST).containsAny());
    }

    @Test
    final void containsAny_withPredicate() {
        for (final String element : combined) {
            assertEquals(origin.contains(element),
                         Streamable.by(origin).containsAny(item -> Objects.equals(item, element)));
        }

        assertThrows(NullPointerException.class, () -> Streamable.by(origin).containsAny((Predicate<Object>) null));
        assertThrows(NullPointerException.class, () -> Streamable.empty().containsAny((Predicate<Object>) null));
    }

    @SuppressWarnings("SuspiciousMethodCalls")
    @Test
    final void containsAll_withPredicate() {
        assertTrue(Streamable.by(combined).containsAll(combined::contains));
        assertTrue(Streamable.by(origin).containsAll(combined::contains));
        assertTrue(Streamable.empty().containsAll(origin::contains));
        assertFalse(Streamable.by(combined).containsAll(origin::contains));

        assertThrows(NullPointerException.class, () -> Streamable.by(origin).containsAll((Predicate<Object>) null));
        assertThrows(NullPointerException.class, () -> Streamable.empty().containsAll((Predicate<Object>) null));
    }

    @Test
    final void contains() {
        for (final String element : combined) {
            assertEquals(origin.contains(element), Streamable.by(origin).contains(element));
        }
        assertEquals(origin.contains(null), Streamable.by(origin).contains(null));
    }

    @Test
    final void containsAny_candidates() {
        assertTrue(Streamable.by(origin).containsAny(combined::stream));
        assertFalse(Streamable.by(origin).containsAny(other::stream));

        assertFalse(Streamable.empty().containsAny(origin::stream));
        assertFalse(Streamable.empty().containsAny(Streamable.empty()));
        assertFalse(Streamable.by(origin).containsAny(Streamable.empty()));

        //noinspection DataFlowIssue
        assertThrows(NullPointerException.class, () -> Streamable.empty().containsAny((Streamable<?>) null));
    }

    @Test
    final void containsAll_candidates() {
        assertTrue(Streamable.by(combined).containsAll(List.of(combined.get(0),
                                                               combined.get(2),
                                                               combined.get(3),
                                                               combined.get(5))::stream));

        assertTrue(Streamable.by(combined).containsAll(origin::stream));
        assertEquals(combined.containsAll(origin), Streamable.by(combined).containsAll(origin::stream));

        assertTrue(Streamable.by(origin).containsAll(EMPTY_LIST::stream));
        assertEquals(origin.containsAll(EMPTY_LIST), Streamable.by(origin).containsAll(EMPTY_LIST::stream));

        assertFalse(Streamable.by(origin).containsAll(other::stream));
        assertEquals(origin.containsAll(other), Streamable.by(origin).containsAll(other::stream));

        assertFalse(Streamable.by(origin).containsAll(combined::stream));
        assertEquals(origin.containsAll(combined), Streamable.by(origin).containsAll(combined::stream));

        assertFalse(Streamable.empty().containsAll(origin::stream));
        assertTrue(Streamable.empty().containsAll(Streamable.empty()));
        assertTrue(Streamable.by(origin).containsAll(Streamable.empty()));

        //noinspection DataFlowIssue
        assertThrows(NullPointerException.class, () -> Streamable.empty().containsAll((Streamable<?>) null));
    }

    @Test
    final void forEach() {
        final List<String> result = new LinkedList<>();
        Streamable.by(origin).forEach(result::add);
        assertEquals(origin, result);
    }

    @Test
    final void forEach_null() {
        assertThrows(NullPointerException.class, () -> Streamable.by(origin).forEach(null));
        assertThrows(NullPointerException.class, () -> Streamable.empty().forEach(null));
        assertThrows(NullPointerException.class, () -> Streamable.by(EMPTY_LIST).forEach(null));
        assertThrows(NullPointerException.class, () -> Streamable.by(EMPTY_LIST).forEach(null));
    }

    @Test
    final void cast() {
        final Streamable<CharSequence> streamable = Streamable.cast(origin::stream);
        assertEquals(origin, streamable.stream().toList());
    }

    @Test
    final void toSet() {
        final List<String> expectedList = Stream.concat(origin.stream(), combined.stream()).toList();
        final Set<String> expectedSet = new HashSet<>(expectedList);
        final Streamable<String> streamable = () -> Stream.concat(origin.stream(), combined.stream());
        assertEquals(expectedList, streamable.toList());
        assertEquals(expectedSet, streamable.toSet());
    }
}