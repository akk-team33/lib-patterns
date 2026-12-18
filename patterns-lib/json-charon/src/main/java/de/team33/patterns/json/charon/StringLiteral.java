package de.team33.patterns.json.charon;

import de.team33.patterns.enums.pan.Values;

import java.util.Optional;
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

    static String parse(final Cursor cursor) throws ScanException {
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
            } catch (final ScanException e) {
                throw new IllegalStateException("should not happen at all", e);
            }
        }

        private void renderNext() throws ScanException {
            try {
                final String plain = cursor.next(PLAIN_CHARS);
                builder.append(plain);
            } catch (final ScanException ignored) {
                final char special = cursor.next();
                final String escaped = mappingPlain(special).map(EscapeMapping::escaped)
                                                            .orElseGet(() -> "\\u%04x".formatted((int) special));
                builder.append(escaped);
            }
        }
    }

    private static final class Parser {

        private final StringBuilder builder;
        private final Cursor cursor;

        private Parser(final Cursor cursor) {
            this.builder = new StringBuilder();
            this.cursor = cursor;
        }

        private String parse() throws ScanException {
            if (cursor.skip('"')) {
                char peeked = cursor.peek();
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
            } else {
                throw new ScanException("expected '\"'", cursor.state(), !cursor.hasNext());
            }
        }

        private void parseEsc() throws ScanException {
            if (cursor.skip('\\')) {
                parseEsc(cursor.next(ESC_CHAR).charAt(0));
            } else {
                throw new ScanException("expected '\\'", cursor.state(), !cursor.hasNext());
            }
        }

        private void parseEsc(final char symbol) throws ScanException {
            if ('u' == symbol) {
                builder.append(parseUTF16());
            } else {
                builder.append(mapping(symbol).plain());
            }
        }

        @SuppressWarnings({"MagicNumber", "NumericCastThatLosesPrecision"})
        private char parseUTF16() throws ScanException {
            final String hex = cursor.next(UTF16_SEQUENCE);
            return (char) Integer.parseInt(hex, 16);
        }

        private void parsePlain() throws ScanException {
            builder.append(cursor.next(PLAIN_CHARS));
        }
    }
}
