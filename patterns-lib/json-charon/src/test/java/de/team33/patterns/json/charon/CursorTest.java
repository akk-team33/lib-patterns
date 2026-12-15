package de.team33.patterns.json.charon;

import de.team33.patterns.arbitrary.mimas.Generator;
import de.team33.patterns.json.charon.temp.Cursor;
import de.team33.patterns.json.charon.testing.Supply;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CursorTest {

    private static final Supply SUPPLY = new Supply();

    static Stream<AnyMoreCase> anyMoreCases() {
        return Stream.of(new AnyMoreCase("", 0, false),
                         new AnyMoreCase(SUPPLY.anyString(), Integer.MAX_VALUE, false),
                         new AnyMoreCase(SUPPLY.anyString(1, 32), 0, true));
    }

    static Stream<PeekCase> peekCases() {
        return Stream.of(new PeekCase("", 0),
                         new PeekCase(SUPPLY.anyString(), Integer.MAX_VALUE),
                         new PeekCase(SUPPLY.anyString(), 0),
                         new PeekCase("more than 10 characters", 10));
    }

    @Test
    final void new_Source_Null() {
        assertThrows(NullPointerException.class, () -> new Cursor(null));
    }

    @ParameterizedTest
    @MethodSource("anyMoreCases")
    final void hasMore(final AnyMoreCase given) {
        final boolean result = given.source().hasMore();
        assertEquals(given.expected, result);
    }

    @ParameterizedTest
    @MethodSource("anyMoreCases")
    final void failIfMore(final AnyMoreCase given) {
        try {
            given.source().failIfMore();
            assertFalse(given.expected);
        } catch (final IllegalArgumentException e) {
            assertTrue(given.expected);
        }
    }

    @ParameterizedTest
    @MethodSource("anyMoreCases")
    final void failIfEOT(final AnyMoreCase given) {
        try {
            given.source().failIfEOT();
            assertTrue(given.expected);
        } catch (final IllegalArgumentException e) {
            assertFalse(given.expected);
        }
    }

    @ParameterizedTest
    @MethodSource("peekCases")
    final void peek(final PeekCase given) {
        final Cursor cursor = given.source();
        try {
            final char result = cursor.peek();
            assertEquals(given.expected(), result);
        } catch (final IllegalArgumentException e) {
            assertNull(given.expected());
        }
        assertEquals(given.index, cursor.index());
    }

    @Test
    final void peek_Pattern() {
        final Pattern pattern = Pattern.compile("[a-fA-F0-9]{4}");
        final Cursor cursor = new Cursor("---01fe--A1b2---");
        assertNull(cursor.peek(pattern));
        assertEquals("01fe", cursor.skip(3).peek(pattern));
        assertEquals("A1b2", cursor.skip(6).peek(pattern));
        assertNull(cursor.skip(1).peek(pattern));
        assertNull(cursor.skip(6).peek(pattern));
        assertThrows(IndexOutOfBoundsException.class, () -> cursor.skip(1).peek(pattern));
    }

    @ParameterizedTest
    @MethodSource("peekCases")
    final void skip(final PeekCase given) {
        final Cursor cursor = given.source();
        final int expected = given.index + 1;
        cursor.skip();
        assertEquals(expected, cursor.index());
    }

    @Test
    final void expect_EOT() {
        final String text = SUPPLY.anyString();
        final int index = text.length();
        final Cursor cursor = new Cursor(text).skip(index);
        final char sample = SUPPLY.anyChar();

        try {
            cursor.expect(sample);
            fail("expected to fail - but index was %d -> %d".formatted(index, cursor.index()));
        } catch (final IllegalArgumentException e) {
            // as expected
        }
    }

    @RepeatedTest(5)
    final void expect_positive() {
        final String text = SUPPLY.anyString(1, 32);
        final int index = SUPPLY.anyInt(text.length());
        final Cursor cursor = new Cursor(text).skip(index);
        final char sample = text.charAt(index);

        cursor.expect(sample);
        assertEquals(index + 1, cursor.index());
    }

    @RepeatedTest(5)
    final void expect_negative() {
        final char sample = Generator.CHARACTERS.charAt(0);
        final String text = SUPPLY.anyString(Generator.CHARACTERS.substring(1));
        final int index = SUPPLY.anyInt(1 + text.length());
        final Cursor cursor = new Cursor(text).skip(index);
        assertThrows(IllegalArgumentException.class, () -> cursor.expect(sample));
    }

    @Test
    final void skipWhitespace_positive() {
        final String head = SUPPLY.anyString();
        final int index = head.length();
        final String text = head + SUPPLY.anyString(10, " \n\r\t");
        final Cursor cursor = new Cursor(text).skip(index);

        cursor.skipWhitespace();
        assertEquals(index + 10, cursor.index());
    }

    @Test
    final void skipWhitespace_negative() {
        final String text = SUPPLY.anyString()
                                  .replace(' ', '_');
        final int index = SUPPLY.anyInt(text.length() + 1);
        final Cursor cursor = new Cursor(text).skip(index);

        cursor.skipWhitespace();
        assertEquals(index, cursor.index());
    }

    @Test
    final void peakUntil() {
        final String head = SUPPLY.anyString(SUPPLY.anyInt(8), "abcdefg");
        final String tail = SUPPLY.anyString(SUPPLY.anyInt(8), "abcdefg");
        final String text = head + ' ' + tail;
        final Cursor cursor = new Cursor(text);

        assertEquals(head, cursor.peekUntil(c -> c == ' '));
        cursor.skip(head.length())
              .expect(' ');
        assertEquals(tail, cursor.peekUntil(c -> c == ' '));
        cursor.skip(tail.length());
        assertFalse(cursor.hasMore());
    }

    @FunctionalInterface
    interface SourceCase {

        String text();

        @SuppressWarnings("SameReturnValue")
        default int index() {
            return 0;
        }

        default Cursor source() {
            return new Cursor(text()).skip(index());
        }
    }

    record PeekCase(String text, int index) implements SourceCase {

        PeekCase {
            index = Integer.min(index, text.length());
        }

        Character expected() {
            return (index < text.length()) ? text.charAt(index) : null;
        }
    }

    record AnyMoreCase(String text, int index, boolean expected) implements SourceCase {

        AnyMoreCase {
            index = Integer.min(index, text.length());
        }
    }
}
