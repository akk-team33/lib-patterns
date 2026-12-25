package de.team33.patterns.cursor.iris.publics;

import de.team33.patterns.arbitrary.mimas.Generator;
import de.team33.patterns.cursor.iris.Cursor;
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

    static Stream<Case> nextSingleCases() {
        final String[] strings = SUPPLY.stream(g -> g.anyString(16, CHARS)).limit(5).toArray(String[]::new);
        final Integer[] indices = SUPPLY.stream(g -> g.anyInt(1, 16)).limit(3).toArray(Integer[]::new);
        return Stream.of(new Case("", 0, '\0', false),
                         new Case(strings[0], 0, strings[0].charAt(0), true),
                         new Case(strings[1], indices[0], strings[1].charAt(indices[0]), true),
                         new Case(strings[2], indices[1], strings[2].charAt(indices[1]), true),
                         new Case(strings[3], indices[2], strings[3].charAt(indices[2]), true),
                         new Case(strings[4], 16, '\0', false));
    }

    static Stream<Case> nextCases() {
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

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void next_single(final Case given) {
        assertEquals(given.hasNext, given.cursor.next().fits());
    }

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void next_delta(final Case given) {
        assertEquals(given.hasNext, given.cursor.next(1).fits());
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void next_char(final Case given) {
        assertEquals(given.hasNext, given.cursor.next(given.character).fits());
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void next_pattern(final Case given) {
        assertEquals(given.hasNext, given.cursor.next(given.pattern()).fits());
    }

    @Test
    final void skip_Pattern_hitBounds() {
        final Cursor cursor = new Cursor("abcde");
        assertFalse(cursor.next(Pattern.compile("a.*f")).skip());
        assertEquals(0, cursor.index());
        assertTrue(cursor.hitBounds());
    }

    @Test
    final void skip_Pattern_successDoesNotHitBounds() {
        final Cursor cursor = new Cursor("abcde");
        assertTrue(cursor.next(Pattern.compile("a.*e")).skip());
        assertEquals(5, cursor.index());
        assertFalse(cursor.hitBounds());
    }

    record Case(Cursor cursor, int index, char character, boolean hasNext) {

        Case {
            if (!cursor.next(index).skip()) {
                throw new IllegalStateException("index out of range");
            }
        }

        Case(final String text, final int index, final char character, final boolean hasNext) {
            this(new Cursor(text), index, character, hasNext);
        }

        final String string() {
            return Character.toString(character);
        }

        final Pattern pattern() {
            return Pattern.compile(Pattern.quote(string()));
        }
    }
}