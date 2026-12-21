package de.team33.patterns.json.charon;

import de.team33.patterns.enums.pan.Values;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.regex.Pattern;

final class StringLiteral {

    private static final Pattern UTF16_SEQUENCE = Pattern.compile("[a-fA-F0-9]{4}");
    private static final Pattern PLAIN_CHARS = Pattern.compile("[^\\\\\"\\x00-\\x1F]+");
    private static final Pattern ESC_CHAR = Pattern.compile("[\\\\/\"bfnrtu]");

    private StringLiteral() {
    }

    static String render(final String source) {
        return new Renderer(source).render();
    }

    static String parse(final Cursor cursor) throws ParseException {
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
        SLASH('/', '/'),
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

    private static final class Renderer {

        private final StringBuilder builder = new StringBuilder();
        private final Cursor cursor;

        private Renderer(final String source) {
            this.cursor = new Cursor(source);
        }

        private String render() {
            try {
                builder.append('"');
                while (cursor.hasNext()) {
                    renderNext();
                }
                return builder.append('"').toString();
            } catch (final ParseException e) {
                throw new IllegalStateException("should not happen at all", e);
            }
        }

        private void renderNext() throws ParseException {
            if (cursor.next(PLAIN_CHARS)
                      .map(builder::append)
                      .isEmpty()) {
                final char special = cursor.next()
                                           .orElseThrow(fault())
                                           .charAt(0);
                final String escaped = mappingPlain(special).map(EscapeMapping::escaped)
                                                            .orElseGet(() -> "\\u%04x".formatted((int) special));
                builder.append(escaped);
            }
        }

        private Supplier<ParseException> fault() {
            return () -> new ParseException("expected at least one more character", cursor);
        }
    }

    private static final class Parser extends ParserBase {

        private static final String EXPECTED_PATTERN = "expected pattern '%s'";
        private final StringBuilder builder;

        private Parser(final Cursor cursor) {
            super(cursor);
            this.builder = new StringBuilder();
        }

        private String parse() throws ParseException {
            char peeked = skip('"').peek();
            while (peeked != '"') {
                if ('\\' == peeked) {
                    skip();
                    parseEsc();
                } else {
                    parsePlain();
                }
                peeked = peek();
            }
            skip();
            return builder.toString();
        }

        private void parseEsc() throws ParseException {
            parseEsc(cursor().next(ESC_CHAR)
                             .orElseThrow(fault(EXPECTED_PATTERN.formatted(ESC_CHAR)))
                             .charAt(0));
        }

        private Supplier<ParseException> fault(final String message) {
            return () -> new ParseException(message, cursor());
        }

        private void parseEsc(final char symbol) throws ParseException {
            if ('u' == symbol) {
                builder.append(parseUTF16());
            } else {
                builder.append(mapping(symbol).plain());
            }
        }

        @SuppressWarnings({"MagicNumber", "NumericCastThatLosesPrecision"})
        private char parseUTF16() throws ParseException {
            return cursor().next(UTF16_SEQUENCE)
                           .map(hex -> (char) Integer.parseInt(hex, 16))
                           .orElseThrow(fault(EXPECTED_PATTERN.formatted(UTF16_SEQUENCE)));
        }

        private void parsePlain() throws ParseException {
            builder.append(cursor().next(PLAIN_CHARS)
                                   .orElseThrow(fault("expected at least one plain character")));
        }
    }
}
