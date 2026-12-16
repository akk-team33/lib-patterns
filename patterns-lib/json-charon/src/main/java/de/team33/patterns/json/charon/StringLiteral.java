package de.team33.patterns.json.charon;

import de.team33.patterns.enums.pan.Values;
import de.team33.patterns.json.charon.temp.Cursor;

import java.util.Optional;
import java.util.regex.Pattern;

final class StringLiteral {

    private static final Pattern UTF16_SEQUENCE = Pattern.compile("[a-fA-F0-9]{4}");
    private static final Pattern PLAIN_CHARS = Pattern.compile("[^\\\\\"]+");
    private static final Pattern ESC_CHAR = Pattern.compile("[\\\\\"bfnrtu]");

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

    static String parse(final Cursor cursor) throws Cursor.Exception {
        return new Parser(cursor).parse();
    }

    private static EscapeMapping mapping(final char symbol) {
        return EscapeMapping.VALUES.findAny(value -> symbol == value.symbol)
                                   .orElseThrow(() -> new IllegalStateException("Unexpected symbol: " + symbol));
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

    private static final class Parser {

        private final StringBuilder builder;
        private final Cursor cursor;

        private Parser(final Cursor cursor) {
            this.builder = new StringBuilder();
            this.cursor = cursor;
        }

        private String parse() throws Cursor.Exception {
            char peeked = cursor.skip('"').peek();
            while (peeked != '"') {
                if ('\\' == peeked) {
                    parseEsc();
                } else {
                    parsePlain();
                }
                peeked = cursor.peek();
            }
            cursor.skip();
            return builder.toString();
        }

        private void parseEsc() throws Cursor.Exception {
            parseEsc(cursor.skip('\\')
                           .next(ESC_CHAR)
                           .charAt(0));
        }

        private void parseEsc(final char symbol) throws Cursor.Exception {
            if ('u' == symbol) {
                builder.append(parseUTF16());
            } else {
                builder.append(mapping(symbol).plain());
            }
        }

        @SuppressWarnings("MagicNumber")
        private char parseUTF16() throws Cursor.Exception {
            final String hex = cursor.next(UTF16_SEQUENCE);
            return (char) Short.parseShort(hex, 16);
        }

        private void parsePlain() throws Cursor.Exception {
            builder.append(cursor.next(PLAIN_CHARS));
        }
    }
}
