package de.team33.patterns.json.charon;

import de.team33.patterns.cursor.alpha.Cursor;
import de.team33.patterns.json.charon.testing.Supply;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StringLiteralTest {

    private static final Supply SUPPLY = new Supply();

    static Stream<ParseCase> parseCases() {
        return Stream.of(new ParseCase("\"\\u0000\\u007f\\u7fff\\u8000\\uffff\"", "\0\u007f\u7fff\u8000\uffff"),
                         new ParseCase("\"\\b\\t\\n\\f\\r\\\\\\/\\\"\"", "\b\t\n\f\r\\/\""),
                         new ParseCase("\"\"", ""),
                         new ParseCase("\"\\\"\\\"\"", "\"\""),
                         new ParseCase("\"\\\"\\\\\\\"\\\\\\\"\\\"\"", "\"\\\"\\\"\""),
                         new ParseCase("\"this\\tcontains\\nseveral\\rescape\\fsequences\"",
                                       "this\tcontains\nseveral\rescape\fsequences"),
                         new ParseCase("\"--\\u0040\\u00AE\\u00bf\\u1234--\"", "--@®¿ሴ--"),
                         new ParseCase(SUPPLY.anyString()));
    }

    static Stream<String> failCases() {
        //noinspection NumericCastThatLosesPrecision
        return Stream.concat(Stream.of("",
                                       SUPPLY.anyString(),
                                       "\"\\'\"",
                                       "\"\\a\"",
                                       "\"\\v\"",
                                       "\"\\x\"",
                                       "\"\\x00\"",
                                       "\"\\x0000\"",
                                       "\"\\0\"",
                                       "\"\\\"",
                                       "\"\\u\"",
                                       "\"\\0\"",
                                       "\"\\u0\"",
                                       "\"\\u00\"",
                                       "\"\\u000\"",
                                       "\"\\v0000\"",
                                       "\"unfinished"),
                             IntStream.range(0, 0x20)
                                      .mapToObj(i -> "\"%c\"".formatted((char) i)));
    }

    static Stream<RenderCase> renderCases() {
        final String plain = SUPPLY.anyString();
        return Stream.of(new RenderCase("\u0000\u0001\u0002\u0003\u0004\u0005\u0006\u0007",
                                        "\"\\u0000\\u0001\\u0002\\u0003\\u0004\\u0005\\u0006\\u0007\""),
                         new RenderCase("\b\t\n\u000b\f\r\u000e\u000f",
                                        "\"\\b\\t\\n\\u000b\\f\\r\\u000e\\u000f\""),
                         new RenderCase("\u0010\u0011\u0012\u0013\u0014\u0015\u0016\u0017",
                                        "\"\\u0010\\u0011\\u0012\\u0013\\u0014\\u0015\\u0016\\u0017\""),
                         new RenderCase("\u0018\u0019\u001a\u001b\u001c\u001d\u001e\u001f",
                                        "\"\\u0018\\u0019\\u001a\\u001b\\u001c\\u001d\\u001e\\u001f\""),
                         new RenderCase("\b\t\n\f\r\\\"", "\"\\b\\t\\n\\f\\r\\\\\\\"\""),
                         new RenderCase(plain, "\"" + plain + "\""),
                         new RenderCase("/", "\"/\""),
                         new RenderCase("", "\"\""),
                         new RenderCase("\"\"", "\"\\\"\\\"\""));
    }

    @Test
    final void render_null() {
        //noinspection DataFlowIssue
        assertThrows(NullPointerException.class, () -> StringLiteral.render(null));
    }

    @ParameterizedTest
    @MethodSource("renderCases")
    final void render(final RenderCase given) {
        final String result = StringLiteral.render(given.plain);
        assertEquals(given.expected, result);
    }

    @ParameterizedTest
    @MethodSource("renderCases")
    final void roundtrip(final RenderCase given) throws ParseException {
        final String stage = StringLiteral.render(given.plain);
        final String result = StringLiteral.parse(new Cursor(stage));
        assertEquals(given.plain, result);
    }

    @RepeatedTest(10)
    final void roundtrip() throws ParseException {
        final String plain = SUPPLY.anyString();
        final String stage = StringLiteral.render(plain);
        final String result = StringLiteral.parse(new Cursor(stage));
        assertEquals(plain, result);
    }

    @ParameterizedTest
    @MethodSource("failCases")
    final void parse_fail(final String given) {
        assertThrows(ParseException.class,
                     () -> StringLiteral.parse(new Cursor(given))); //.printStackTrace();
    }

    @ParameterizedTest
    @MethodSource("parseCases")
    final void parse(final ParseCase given) throws ParseException {
        final String result = StringLiteral.parse(given.cursor());
        assertEquals(given.plain, result);
    }

    record RenderCase(String plain, String expected) {

        @Override
        public String toString() {
            return expected;
        }
    }

    record ParseCase(String quoted, String plain) {

        ParseCase(final String plain) {
            this("\"" + plain + "\"", plain);
        }

        final Cursor cursor() {
            return new Cursor(quoted);
        }

        @Override
        public String toString() {
            return quoted;
        }
    }
}