package de.team33.patterns.json.charon;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.streamable.galatea.Buffer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

final class Parser {

    private static final Pattern WHITESPACE = Pattern.compile("\\s*");
    private static final Pattern NUMBER = Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");
    private static final Pattern NULL = Pattern.compile("null");
    private static final Pattern BOOLEAN = Pattern.compile("true|false");
    private static final Pattern START_VALUE = Pattern.compile("[{\\[\"ntf0-9-]");
    private static final Pattern EOT = Pattern.compile("$");
    private static final char COMMA = ',';
    private static final char COLON = ':';

    private final Cursor cursor;

    Parser(final String source) {
        this.cursor = new Cursor(source);
    }

    Json.Value parse() throws CursorException {
        cursor.skip(WHITESPACE);
        final Json.Value result = parseValue();
        peekEtx();
        return result;
    }

    private void peekEtx() throws CursorException {
        try {
            cursor.peek(EOT);
        } catch (final CursorException e) {
            throw new CursorException("expected end of text [␃]", e.state(), e);
        }
    }

    private char peekStartValue() throws CursorException {
        try {
            return cursor.peek(START_VALUE).charAt(0);
        } catch (final CursorException e) {
            throw new CursorException("expected JSON value: one of {null, BOOLEAN, NUMBER, STRING, ARRAY, OBJECT}",
                                      e.state(), e);
        }
    }

    private Json.Value parseValue() throws CursorException {
        final Json.Value result = parseValue(peekStartValue());
        cursor.skip(WHITESPACE);
        return result;
    }

    private Json.Value parseValue(final char next) throws CursorException {
        return switch (next) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 'n' -> parseNull();
            case 't', 'f' -> parseBoolean();
            default -> parseNumber();
        };
    }

    private Json.Value parseObject() throws CursorException {
        cursor.skip('{').skip(WHITESPACE);
        final Map<String, Json.Value> stage = new LinkedHashMap<>();
        if (!cursor.hasNext('}')) {
            parseObjectBody(stage);
        }
        cursor.skip('}');
        return Json.value(stage);
    }

    private void parseObjectBody(final Map<? super String, ? super Json.Value> stage) throws CursorException {
        char next = cursor.hasNext() ? COMMA : 0;
        while (COMMA == next) {
            parseMember(stage);
            next = cursor.peek();
            if (COMMA == next) {
                cursor.skip()
                      .skip(WHITESPACE);
            }
        }
    }

    private void parseMember(final Map<? super String, ? super Json.Value> stage) throws CursorException {
        final Json.Value next = parseString();
        cursor.skip(WHITESPACE);
        final String name = next.asString();
        cursor.skip(COLON)
              .skip(WHITESPACE);
        final Json.Value value = parseValue();
        stage.put(name, value);
    }

    private Json.Value parseArray() throws CursorException {
        final Buffer<Json.Value> buffer = Buffer.empty();
        cursor.skip('[').skip(WHITESPACE);
        if (!cursor.hasNext(']')) {
            parseArrayBody(buffer);
        }
        cursor.skip(']');
        return Json.value(FinalList.by(buffer));
    }

    private void parseArrayBody(final Buffer<? super Json.Value> buffer) throws CursorException {
        char next = cursor.hasNext() ? COMMA : 0;
        while (COMMA == next) {
            buffer.add(parseValue());
            next = cursor.peek();
            if (COMMA == next) {
                cursor.skip()
                      .skip(WHITESPACE);
            }
        }
    }

    private Json.Value parseString() throws CursorException {
        final Cursor.State state = cursor.state();
        try {
            return Json.value(StringLiteral.parse(cursor));
        } catch (final CursorException e) {
            throw new CursorException("expected JSON string literal", state, e);
        }
    }

    @SuppressWarnings("SameReturnValue")
    private Json.Value parseNull() throws CursorException {
        final Cursor.State state = cursor.state();
        try {
            cursor.skip(NULL);
            return Json.NULL;
        } catch (final CursorException e) {
            throw new CursorException("expected JSON null", state, e);
        }
    }

    private Json.Value parseBoolean() throws CursorException {
        final Cursor.State state = cursor.state();
        try {
            final String candidate = cursor.next(BOOLEAN);
            return Json.value("true".equals(candidate));
        } catch (final CursorException e) {
            throw new CursorException("expected JSON boolean", state, e);
        }
    }

    private Json.Value parseNumber() throws CursorException {
        final Cursor.State state = cursor.state();
        try {
            final String candidate = cursor.next(NUMBER);
            final BigDecimal number = new BigDecimal(candidate);
            return Json.value(number);
        } catch (final CursorException e) {
            throw new CursorException("expected JSON number", state, e);
        }
    }
}
