package de.team33.patterns.json.charon;

import de.team33.patterns.enums.pan.Values;

import java.util.Optional;
import java.util.regex.Pattern;

final class StringLiteral {

    private static final Pattern UTF16_SEQUENCE = Pattern.compile("[a-fA-F0-9]{4}");

    private StringLiteral() {
    }

    static String render(final String source) {
        final StringBuilder result = new StringBuilder().append('"');
        for (int index = 0; index < source.length(); ++index) {
            final char next = source.charAt(index);
            final String quoted = mappingPlain(next).map(EscapeMapping::escaped)
                                                    .orElseGet(() -> Character.toString(next));
            result.append(quoted);
        }
        return result.append('"').toString();
    }

    static String parse(final Cursor cursor) {
        return new Parser(cursor).parse();
    }

    private static IllegalArgumentException parseException(final Cursor cursor, final char symbol) {
        return new IllegalArgumentException(
                "unexpected escape sequence: '\\%c' at index %d".formatted(symbol, cursor.index() - 1));
    }

    private static Optional<EscapeMapping> mappingSymbol(final char symbol) {
        return EscapeMapping.VALUES.findAny(value -> symbol == value.symbol);
    }

    private static Optional<EscapeMapping> mappingPlain(final char plain) {
        return EscapeMapping.VALUES.findAny(value -> plain == value.plain);
    }

    private enum EscapeMapping {

        BACKSLASH('\\', '\\'),
        DOUBLE_QUOTE('"', '"'),
        BACKSPACE('\b', 'b'),
        FORM_FEED('\f', 'f'),
        NEW_LINE('\n', 'n'),
        CARRIAGE_RETURN('\r', 'r'),
        TABULATOR('\t', 't');

        private static final Values<EscapeMapping> VALUES = Values.of(EscapeMapping.class);

        private final char plain;
        private final char symbol;

        EscapeMapping(final char plain, final char symbol) {
            this.plain = plain;
            this.symbol = symbol;
        }

        final char plain() {
            return plain;
        }

        final String escaped() {
            return "\\" + symbol;
        }
    }

    private static final class Parser extends Cursing {

        private final StringBuilder builder = new StringBuilder();

        private Parser(final Cursor cursor) {
            super(cursor);
        }

        final String parse() {
            char peeked = expect('"').peek();
            while (peeked != '"') {
                if (peeked == '\\') {
                    parseEsc();
                } else {
                    parsePlain();
                }
                peeked = peek();
            }
            cursor().skip(1);
            return builder.toString();
        }

        private void parseEsc() {
            final char symbol = expect('\\').peek();
            if ('u' == symbol) {
                cursor().skip(1);
                final String hex = cursor().next(UTF16_SEQUENCE).orElseThrow(fault("Expected an utf-16 sequence"));
                final char plain = (char) Short.parseShort(hex, 16);
                builder.append(plain);
            } else {
                final char plain = mappingSymbol(symbol).map(EscapeMapping::plain)
                                                        .orElseThrow(() -> parseException(cursor(), symbol));
                cursor().skip(1);
                builder.append(plain);
            }
        }

        private void parsePlain() {
            final String next = cursor().next(Pattern.compile("[^\\\\\"]+"))
                                        .orElseThrow(fault("expected any plain character"));
            builder.append(next);
        }
    }
}
