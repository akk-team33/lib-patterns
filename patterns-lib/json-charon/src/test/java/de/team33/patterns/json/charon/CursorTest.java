package de.team33.patterns.json.charon;

import de.team33.patterns.arbitrary.mimas.Generator;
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

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void hasNext_single(final NextCase given) {
        assertEquals(given.hasNext, given.cursor.hasNext());
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void hasNext_char(final NextCase given) {
        assertEquals(given.hasNext, given.cursor.hasNext(given.character));
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void hasNext_String(final NextCase given) {
        assertEquals(given.hasNext, given.cursor.hasNext(given.string()));
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void hasNext_Pattern(final NextCase given) {
        assertEquals(given.hasNext, given.cursor.hasNext(given.pattern()));
    }

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void next_single(final NextCase given) {
        final String result = given.cursor.next().orElse(null);
        if (given.hasNext) {
            assertEquals(given.string(), result);
            assertEquals(given.index + result.length(), given.cursor.index());
        } else {
            assertNull(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void next_char(final NextCase given) {
        final String result = given.cursor.next(given.character()).orElse(null);
        if (given.hasNext) {
            assertEquals(given.string(), result);
            assertEquals(given.index + result.length(), given.cursor.index());
        } else {
            assertNull(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void next_String(final NextCase given) {
        final String result = given.cursor.next(given.string()).orElse(null);
        if (given.hasNext) {
            assertEquals(given.string(), result);
            assertEquals(given.index + result.length(), given.cursor.index());
        } else {
            assertNull(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void next_Pattern(final NextCase given) {
        final String result = given.cursor.next(given.pattern()).orElse(null);
        if (given.hasNext) {
            assertEquals(given.string(), result);
            assertEquals(given.index + result.length(), given.cursor.index());
        } else {
            assertNull(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void peek_single(final NextCase given) {
        final String result = given.cursor.peek().orElse(null);
        assertEquals(given.index, given.cursor.index());
        if (given.hasNext) {
            assertEquals(given.string(), result);
        } else {
            assertNull(result);
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void peek_char(final NextCase given) {
        final String result = given.cursor.peek(given.character()).orElse(null);
        assertEquals(given.index, given.cursor.index());
        if (given.hasNext) {
            assertEquals(given.string(), result);
        } else {
            assertNull(result);
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void peek_String(final NextCase given) {
        final String result = given.cursor.peek(given.string()).orElse(null);
        assertEquals(given.index, given.cursor.index());
        if (given.hasNext) {
            assertEquals(given.string(), result);
        } else {
            assertNull(result);
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void peek_Pattern(final NextCase given) {
        final String result = given.cursor.peek(given.pattern()).orElse(null);
        assertEquals(given.index, given.cursor.index());
        if (given.hasNext) {
            assertEquals(given.string(), result);
        } else {
            assertNull(result);
        }
    }

    @ParameterizedTest
    @MethodSource("nextSingleCases")
    final void skip_single(final NextCase given) {
        final Cursor result = given.cursor.skip();//.orElse(null);
        if (given.hasNext) {
            assertSame(given.cursor(), result);
            assertEquals(given.index + 1, given.cursor.index());
        } else {
            assertNull(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void skip_char(final NextCase given) {
        final Cursor result = given.cursor.skip(given.character()).orElse(null);
        if (given.hasNext) {
            assertSame(given.cursor, result);
            assertEquals(given.index + 1, result.index());
        } else {
            assertNull(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void skip_String(final NextCase given) {
        final Cursor result = given.cursor.skip(given.string()).orElse(null);
        if (given.hasNext) {
            assertSame(given.cursor, result);
            assertEquals(given.index + given.string().length(), result.index());
        } else {
            assertNull(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    @ParameterizedTest
    @MethodSource("nextCases")
    final void skip_Pattern(final NextCase given) {
        final Cursor result = given.cursor.skip(given.pattern()).orElse(null);
        if (given.hasNext) {
            assertSame(given.cursor, result);
            assertEquals(given.index + given.string().length(), result.index());
        } else {
            assertNull(result);
            assertEquals(given.index, given.cursor.index());
        }
    }

    record NextCase(String text, int index, Cursor cursor, char character, boolean hasNext) {

        NextCase {
            cursor = new Cursor(text).skip(index);
        }

        final String string() {
            return Character.toString(character);
        }

        final Pattern pattern() {
            return Pattern.compile(Pattern.quote(string()));
        }
    }
}