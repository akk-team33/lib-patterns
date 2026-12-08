package de.team33.patterns.json.charon;

import de.team33.patterns.arbitrary.mimas.Generator;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class CursorTest {

    private static final Generator SUPPLY = new Generator.Basic();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ-abcdefghijklmnopqrstuvwxyz 0123456789";

    private final String text = SUPPLY.anyString(0, 64, CHARACTERS);
    private final Cursor cursor = new Cursor(text).skip(SUPPLY.anyInt(1 + text.length()));
    private final int index0 = cursor.index();

    private String anyUnexpected() {
        String unexpected = SUPPLY.anyString(8, CHARACTERS);
        while (text.contains(unexpected)) {
            unexpected = SUPPLY.anyString(8, CHARACTERS);
        }
        return unexpected;
    }

    @RepeatedTest(20)
    final void hasNext() {
        assertEquals(text.length() > cursor.index(), cursor.hasNext());
    }

    @Test
    final void hasNext_fail() {
        assertThrows(IndexOutOfBoundsException.class, () -> cursor.skip(1 + text.length()));
        assertThrows(IndexOutOfBoundsException.class, () -> cursor.skip(-1 - text.length()));
        assertEquals(index0, cursor.index());
    }

    @RepeatedTest(20)
    final void next_present() {
        final String expected = text.substring(index0, Integer.min(index0 + 4, text.length()));
        final Pattern pattern = Pattern.compile(Pattern.quote(expected));
        assertEquals(expected, cursor.next(pattern).orElse(null));
        assertEquals(index0 + expected.length(), cursor.index());
    }

    @RepeatedTest(20)
    final void next_empty() {
        final String unexpected = anyUnexpected();
        final Pattern pattern = Pattern.compile(Pattern.quote(unexpected));
        assertTrue(cursor.next(pattern).isEmpty());
        assertEquals(index0, cursor.index());
    }

    @RepeatedTest(20)
    final void peek_present() {
        final String expected = text.substring(index0, Integer.min(index0 + 4, text.length()));
        final Pattern pattern = Pattern.compile(Pattern.quote(expected));
        assertEquals(expected, cursor.peek(pattern).orElse(null));
        assertEquals(index0, cursor.index());
    }

    @RepeatedTest(20)
    final void peek_empty() {
        final String unexpected = anyUnexpected();
        final Pattern pattern = Pattern.compile(Pattern.quote(unexpected));
        assertTrue(cursor.peek(pattern).isEmpty());
        assertEquals(index0, cursor.index());
    }
}