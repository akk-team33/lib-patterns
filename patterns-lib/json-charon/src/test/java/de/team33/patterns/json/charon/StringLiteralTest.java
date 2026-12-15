package de.team33.patterns.json.charon;

import de.team33.patterns.json.charon.temp.Cursor;
import de.team33.patterns.json.charon.testing.Supply;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class StringLiteralTest {

    private static final Supply SUPPLY = new Supply();

    static Stream<Case> parseCases() {
        return Stream.of(new Case("", null),
                         new Case(SUPPLY.anyString(), null),
                         new Case("\"\"", ""),
                         new Case("\"\\\"\\\"\"", "\"\""),
                         new Case("\"\\\"\\\\\\\"\\\\\\\"\\\"\"", "\"\\\"\\\"\""),
                         new Case("\"this\\tcontains\\nseveral\\rescape\\fsequences\"",
                                       "this\tcontains\nseveral\rescape\fsequences"),
                         new Case("\"--\\u0040\\u00AE\\u00bf\\u1234--\"", "--@®¿ሴ--", "\"--@®¿ሴ--\""),
                         new Case("\"--\\u40--\"", null),
                         new Case("\"--\\v0040--\"", null),
                         new Case(SUPPLY.anyString()));
    }

    static Stream<Case> renderCases() {
        return parseCases().filter(parseCase -> null != parseCase.plain);
    }

    @Test
    final void render_null() {
        //noinspection DataFlowIssue
        assertThrows(NullPointerException.class, () -> StringLiteral.render(null));
    }

    @ParameterizedTest
    @MethodSource("renderCases")
    final void render(final Case given) {
        final var result = StringLiteral.render(given.plain);
        assertEquals(given.rendered, result);
    }

    @ParameterizedTest
    @MethodSource("parseCases")
    final void parse(final Case given) {
        try {
            final String result = StringLiteral.parse(given.cursor());
            assertNotNull(given.plain);
            assertEquals(given.plain, result);
        } catch (final IllegalArgumentException | IndexOutOfBoundsException e) {
            // e.printStackTrace();
            assertNull(given.plain);
            // -> as expected
        }
    }

    record Case(String quoted, String plain, String rendered) {

        Case(final String quoted, final String plain) {
            this(quoted, plain, quoted);
        }

        Case(final String plain) {
            this("\"" + plain + "\"", plain);
        }

        final Cursor cursor() {
            return new Cursor(quoted);
        }
    }
}