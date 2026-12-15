package de.team33.patterns.json.charon;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.json.charon.temp.Cursor;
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

    Json.Value parse() {
        cursor.skip(WHITESPACE);
        final Json.Value result = parseValue();
        cursor.peek(EOT);
        return result;
    }

    private Json.Value parseValue() {
        final Json.Value result = parseValue(cursor.peek(START_VALUE).charAt(0));
        cursor.skip(WHITESPACE);
        return result;
    }

    private Json.Value parseValue(final char next) {
        return switch (next) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 'n' -> parseNull();
            case 't', 'f' -> parseBoolean();
            default -> parseNumber();
        };
    }

    private Json.Value parseObject() {
        cursor.skip('{').skip(WHITESPACE);
        final Map<String, Json.Value> stage = new LinkedHashMap<>();
        if (!cursor.hasNext('}')) {
            parseObjectBody(stage);
        }
        cursor.skip('}');
        return Json.value(stage);
    }

    private void parseObjectBody(final Map<? super String, ? super Json.Value> stage) {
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

    private void parseMember(final Map<? super String, ? super Json.Value> stage) {
        final Json.Value next = parseValue();
        if (next.isString()) {
            final String name = next.asString();
            cursor.skip(COLON)
                  .skip(WHITESPACE);
            final Json.Value value = parseValue();
            stage.put(name, value);
        } else {
            throw new IllegalArgumentException(
                    "expected a value of type %s - but was %s".formatted(Json.Type.STRING, next.type()));
        }
    }

    private Json.Value parseArray() {
        final Buffer<Json.Value> buffer = Buffer.empty();
        cursor.skip('[').skip(WHITESPACE);
        if (!cursor.hasNext(']')) {
            parseArrayBody(buffer);
        }
        cursor.skip(']');
        return Json.value(FinalList.by(buffer));
    }

    private void parseArrayBody(final Buffer<? super Json.Value> buffer) {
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

    private Json.Value parseString() {
        return Json.value(StringLiteral.parse(cursor));
    }

    @SuppressWarnings("SameReturnValue")
    private Json.Value parseNull() {
        cursor.skip(NULL);
        return Json.NULL;
    }

    private Json.Value parseBoolean() {
        final String candidate = cursor.next(BOOLEAN);
        return Json.value("true".equals(candidate));
    }

    private Json.Value parseNumber() {
        final String candidate = cursor.next(NUMBER);
        final BigDecimal number = new BigDecimal(candidate);
        return Json.value(number);
    }
}
