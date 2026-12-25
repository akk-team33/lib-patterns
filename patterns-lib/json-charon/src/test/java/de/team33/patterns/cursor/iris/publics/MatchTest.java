package de.team33.patterns.cursor.iris.publics;

import de.team33.patterns.arbitrary.mimas.Generator;
import de.team33.patterns.cursor.iris.Cursor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class MatchTest {

    private static final Generator SUPPLY = new Generator.Basic();
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ-abcdefghijklmnopqrstuvwxyz 0123456789";
    private static final String OTHERS = "!§$%&/()=?äöüÄÖÜß§";

    static Stream<Case> cases() {
        final char[] others = SUPPLY.anyString(3, OTHERS).toCharArray();
        final String[] strings = SUPPLY.stream(g -> g.anyString(16, CHARS)).limit(6).toArray(String[]::new);
        final Integer[] indices = SUPPLY.stream(g -> g.anyInt(1, 16)).limit(4).toArray(Integer[]::new);
        return Stream.of(new Case("", 0, SUPPLY.anyChar(), false),
                         new Case(strings[0], 0, strings[0].charAt(0), true),
                         new Case(strings[1], 0, others[0], false),
                         new Case(strings[2], indices[0], strings[2].charAt(indices[0]), true),
                         new Case(strings[3], indices[1], others[1], false),
                         new Case(strings[4], indices[2], strings[4].charAt(indices[2]), true),
                         new Case(strings[5], indices[3], others[2], false),
                         new Case(SUPPLY.anyString(16), 16, SUPPLY.anyChar(), false));
    }

    private static void verify(final Case given, final ParseException caught) {
        assertFalse(given.fits);
        assertEquals(given.index, given.cursor.index());
        if (caught.hitEtx()) {
            assertEquals(given.cursor.text().length(), given.cursor.index());
        } else {
            assertNotEquals(given.cursor.text().length(), given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("cases")
    final void fits(final Case given) {
        assertEquals(given.fits, given.cursor.next(given.character).fits());
    }

    @ParameterizedTest
    @MethodSource("cases")
    final void skip(final Case given) {
        final boolean result = given.cursor.next(given.character()).skip();
        if (given.fits) {
            assertTrue(result);
            assertEquals(given.index + 1, given.cursor.index());
        } else {
            assertFalse(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("cases")
    final void peek(final Case given) {
        try {
            final String result = given.cursor.next(given.character())
                                              .peek()
                                              .orElseThrow(() -> new ParseException("peek())", given.cursor));
            assertTrue(given.fits);
            assertEquals(given.string(), result);
            assertEquals(given.index, given.cursor.index());
        } catch (final ParseException e) {
            verify(given, e);
        }
    }

    @ParameterizedTest
    @MethodSource("cases")
    final void take(final Case given) {
        try {
            final String result = given.cursor.next(given.character()).take()
                                              .orElseThrow(() -> new ParseException("take()", given.cursor));
            assertTrue(given.fits);
            assertEquals(given.string(), result);
            assertEquals(given.index + result.length(), given.cursor.index());
        } catch (final ParseException e) {
            verify(given, e);
        }
    }

    record Case(Cursor cursor, int index, char character, boolean fits) {

        Case {
            if (!cursor.next(index).skip()) {
                throw new IllegalStateException("index out of range");
            }
        }

        Case(final String text, final int index, final char character, final boolean fits) {
            this(new Cursor(text), index, character, fits);
        }

        final String string() {
            return Character.toString(character);
        }
    }

    private static class ParseException extends Exception {

        private final Cursor cursor;

        ParseException(final String message, final Cursor cursor) {
            super(message);
            this.cursor = cursor;
        }

        final boolean hitEtx() {
            return cursor.hitBounds();
        }
    }
}