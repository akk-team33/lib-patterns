package de.team33.patterns.json.charon;

import de.team33.patterns.arbitrary.mimas.Generator;
import de.team33.patterns.json.charon.testing.Supply;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CursingTest {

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

    @ParameterizedTest
    @MethodSource("anyMoreCases")
    final void failIfMore(final AnyMoreCase given) {
        try {
            given.cursing().failIfMore();
            assertFalse(given.expected);
        } catch (final IllegalArgumentException e) {
            assertTrue(given.expected);
        }
    }

    @ParameterizedTest
    @MethodSource("anyMoreCases")
    final void failIfEOT(final AnyMoreCase given) {
        try {
            given.cursing().failIfEOT();
            assertTrue(given.expected);
        } catch (final IllegalArgumentException e) {
            assertFalse(given.expected);
        }
    }

    @ParameterizedTest
    @MethodSource("peekCases")
    final void peek(final PeekCase given) {
        final Cursing cursing = given.cursing();
        try {
            final char result = cursing.peek();
            assertEquals(given.expected(), result);
        } catch (final IllegalArgumentException e) {
            assertNull(given.expected());
        }
        assertEquals(given.index, cursing.cursor().index());
    }

    @Test
    final void read_Pattern() {
        final Pattern pattern = Pattern.compile("[a-fA-F0-9]{4}");
        final Cursing cursing = new Cursing(new Cursor("---01fe--A1b2C3e---"));
        assertNull(cursing.read(pattern).orElse(null));
        assertEquals("01fe", cursing.skip(3).read(pattern).orElse(null));
        assertEquals("A1b2", cursing.skip(2).read(pattern).orElse(null));
        assertNull(cursing.read(pattern).orElse(null));
        assertNull(cursing.skip(6).read(pattern).orElse(null));
        assertThrows(IndexOutOfBoundsException.class, () -> cursing.skip(1));
    }

    @ParameterizedTest
    @MethodSource("peekCases")
    final void skip(final PeekCase given) {
        final Cursing cursing = given.cursing();
        final int expected = given.index + 1;
        try {
            cursing.skip();
            assertEquals(expected, cursing.cursor().index());
        } catch (final IndexOutOfBoundsException e) {
            assertEquals(given.index, given.text.length());
        }
    }

    @Test
    final void expect_EOT() {
        final String text = SUPPLY.anyString();
        final int index = text.length();
        final Cursing cursing = new Cursing(new Cursor(text)).skip(index);
        final char sample = SUPPLY.anyChar();

        try {
            cursing.expect(sample);
            fail("expected to fail - but index was %d -> %d".formatted(index, cursing.cursor().index()));
        } catch (final IllegalArgumentException e) {
            // as expected
        }
    }

    @RepeatedTest(5)
    final void expect_positive() {
        final String text = SUPPLY.anyString(1, 32);
        final int index = SUPPLY.anyInt(text.length());
        final Cursing cursing = new Cursing(new Cursor(text)).skip(index);
        final char sample = text.charAt(index);

        cursing.expect(sample);
        assertEquals(index + 1, cursing.cursor().index());
    }

    @RepeatedTest(5)
    final void expect_negative() {
        final char sample = Generator.CHARACTERS.charAt(0);
        final String text = SUPPLY.anyString(Generator.CHARACTERS.substring(1));
        final int index = SUPPLY.anyInt(1 + text.length());
        final Cursing cursing = new Cursing(new Cursor(text)).skip(index);
        assertThrows(IllegalArgumentException.class, () -> cursing.expect(sample));
    }

    @Test
    final void skipWhitespace_positive() {
        final String head = SUPPLY.anyString();
        final int index = head.length();
        final String text = head + SUPPLY.anyString(10, " \n\r\t");
        final Cursing cursing = new Cursing(new Cursor(text)).skip(index);

        cursing.read(Patterns.WHITESPACE);
        assertEquals(index + 10, cursing.cursor().index());
    }

    @Test
    final void skipWhitespace_negative() {
        final String text = SUPPLY.anyString()
                                  .replace(' ', '_');
        final int index = SUPPLY.anyInt(text.length() + 1);
        final Cursing cursing = new Cursing(new Cursor(text)).skip(index);

        cursing.read(Patterns.WHITESPACE);
        assertEquals(index, cursing.cursor().index());
    }

    @FunctionalInterface
    interface SourceCase {

        String text();

        @SuppressWarnings("SameReturnValue")
        default int index() {
            return 0;
        }

        default Cursing cursing() {
            return new Cursing(new Cursor(text())).skip(index());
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
