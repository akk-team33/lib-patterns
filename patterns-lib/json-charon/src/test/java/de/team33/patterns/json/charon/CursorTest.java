package de.team33.patterns.json.charon;

import de.team33.patterns.arbitrary.mimas.Generator;
import de.team33.patterns.cursor.alpha.Cursor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CursorTest {

    private static final Generator SUPPLY = new Generator.Basic();
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ-abcdefghijklmnopqrstuvwxyz 0123456789";
    private static final String OTHERS = "!§$%&/()=?äöüÄÖÜß§";

    static Stream<NextCase> nextSingleCases() {
        final String[] strings = SUPPLY.stream(g -> g.anyString(16, CHARS)).limit(5).toArray(String[]::new);
        final Integer[] indices = SUPPLY.stream(g -> g.anyInt(1, 16)).limit(3).toArray(Integer[]::new);
        return Stream.of(new NextCase("", 0, null, '\0', false),
                         new NextCase(strings[0], 0, null, strings[0].charAt(0), true),
                         new NextCase(strings[1], indices[0], null, strings[1].charAt(indices[0]), true),
                         new NextCase(strings[2], indices[1], null, strings[2].charAt(indices[1]), true),
                         new NextCase(strings[3], indices[2], null, strings[3].charAt(indices[2]), true),
                         new NextCase(strings[4], 16, null, '\0', false));
    }

    static Stream<NextCase> nextCases() {
        final char[] others = SUPPLY.anyString(3, OTHERS).toCharArray();
        final String[] strings = SUPPLY.stream(g -> g.anyString(16, CHARS)).limit(6).toArray(String[]::new);
        final Integer[] indices = SUPPLY.stream(g -> g.anyInt(1, 16)).limit(4).toArray(Integer[]::new);
        return Stream.of(new NextCase("", 0, null, SUPPLY.anyChar(), false),
                         new NextCase(strings[0], 0, null, strings[0].charAt(0), true),
                         new NextCase(strings[1], 0, null, others[0], false),
                         new NextCase(strings[2], indices[0], null, strings[2].charAt(indices[0]), true),
                         new NextCase(strings[3], indices[1], null, others[1], false),
                         new NextCase(strings[4], indices[2], null, strings[4].charAt(indices[2]), true),
                         new NextCase(strings[5], indices[3], null, others[2], false),
                         new NextCase(SUPPLY.anyString(16), 16, null, SUPPLY.anyChar(), false));
    }

    private static void verify(final NextCase given, final ParseException caught) {
        assertFalse(given.hasNext);
        assertEquals(given.index, given.cursor.index());
        if (caught.hitEtx()) {
            assertEquals(given.text.length(), given.cursor.index());
        } else {
            assertNotEquals(given.text.length(), given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void hasNext_single(final NextCase given) {
        assertEquals(given.hasNext, given.cursor.match().hasNext());
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void hasNext_char(final NextCase given) {
        assertEquals(given.hasNext, given.cursor.match(given.character).hasNext());
    }

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void next_single(final NextCase given) {
        try {
            final char result = given.cursor.match().next()
                                            .orElseThrow(() -> new ParseException("next_single", given.cursor))
                                            .charAt(0);
            assertTrue(given.hasNext);
            assertEquals(given.character(), result);
            assertEquals(given.index + 1, given.cursor.index());
        } catch (final ParseException e) {
            verify(given, e);
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void next_Pattern(final NextCase given) {
        try {
            final String result = given.cursor.match(given.pattern()).next()
                                              .orElseThrow(() -> new ParseException("next_Pattern", given.cursor));
            assertTrue(given.hasNext);
            assertEquals(given.string(), result);
            assertEquals(given.index + result.length(), given.cursor.index());
        } catch (final ParseException e) {
            verify(given, e);
        }
    }

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void peek_single(final NextCase given) {
        try {
            final char result = given.cursor.match()
                                            .peek()
                                            .orElseThrow(() -> new ParseException("peek_single", given.cursor))
                                            .charAt(0);
            assertTrue(given.hasNext);
            assertEquals(given.character(), result);
            assertEquals(given.index, given.cursor.index());
        } catch (final ParseException e) {
            verify(given, e);
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void peek_Pattern(final NextCase given) {
        try {
            final String result = given.cursor.match(given.pattern())
                                              .peek()
                                              .orElseThrow(() -> new ParseException("peek_Pattern", given.cursor));
            assertTrue(given.hasNext);
            assertEquals(given.string(), result);
            assertEquals(given.index, given.cursor.index());
        } catch (final ParseException e) {
            verify(given, e);
        }
    }

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void skip_single(final NextCase given) {
        if (given.cursor.match().skip()) {
            assertTrue(given.hasNext);
            assertEquals(given.index + 1, given.cursor.index());
        } else {
            assertFalse(given.hasNext);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void skip_char(final NextCase given) {
        if (given.cursor.match(given.character()).skip()) {
            assertTrue(given.hasNext);
            assertEquals(given.index + 1, given.cursor.index());
        } else {
            assertFalse(given.hasNext);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void skip_Pattern(final NextCase given) {
        if (given.cursor.match(given.pattern()).skip()) {
            assertTrue(given.hasNext);
            assertEquals(given.index + 1, given.cursor.index());
        } else {
            assertFalse(given.hasNext);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @Test
    final void skip_Pattern_hitEnd() {
        final Cursor cursor = new Cursor("abcde");
        assertFalse(cursor.match(Pattern.compile("a.*f")).skip());
        assertEquals(0, cursor.index());
        assertTrue(cursor.hitBounds());
    }

    @Test
    final void skip_Pattern_successDoesNotHitBounds() {
        final Cursor cursor = new Cursor("abcde");
        assertTrue(cursor.match(Pattern.compile("a.*e")).skip());
        assertEquals(5, cursor.index());
        assertFalse(cursor.hitBounds());
    }

    record NextCase(String text, int index, Cursor cursor, char character, boolean hasNext) {

        NextCase {
            cursor = new Cursor(text);
            if (!cursor.match(index).skip()) {
                throw new IllegalStateException("index out of range");
            }
        }

        final String string() {
            return Character.toString(character);
        }

        final Pattern pattern() {
            return Pattern.compile(Pattern.quote(string()));
        }
    }
}