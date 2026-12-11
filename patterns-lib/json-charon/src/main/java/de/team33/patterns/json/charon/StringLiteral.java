package de.team33.patterns.json.charon;

import de.team33.patterns.enums.pan.Values;

import java.util.Optional;
import java.util.regex.Pattern;

final class StringLiteral {

    private static final Pattern UTF16_SEQUENCE = Pattern.compile("[a-fA-F0-9]{4}");
    private static final Pattern PLAIN_CHARS = Pattern.compile("[^\\\\\"]+");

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

        private String parse() {
            char peeked = expect('"').peek();
            while (peeked != '"') {
                if ('\\' == peeked) {
                    parseEsc();
                } else {
                    parsePlain();
                }
                peeked = peek();
            }
            skip();
            return builder.toString();
        }

        private void parseEsc() {
            expect('\\');
            final char symbol = peek();
            if ('u' == symbol) {
                skip();
                final String hex = cursor().next(UTF16_SEQUENCE)
                                           .orElseThrow(fail("Expected an utf-16 sequence"));
                final char plain = (char) Short.parseShort(hex, 16);
                builder.append(plain);
            } else {
                final char plain = mappingSymbol(symbol).map(EscapeMapping::plain)
                                                        .orElseThrow(fail("Expected a one of {\\\"bfnrt}"));
                skip();
                builder.append(plain);
            }
        }

        private void parsePlain() {
            final String plain = cursor().next(PLAIN_CHARS)
                                         .orElseThrow(fail("expected some plain characters"));
            builder.append(plain);
        }
    }
}
