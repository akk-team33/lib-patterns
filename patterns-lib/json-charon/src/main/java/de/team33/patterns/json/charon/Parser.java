package de.team33.patterns.json.charon;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.json.charon.temp.Cursor;
import de.team33.patterns.streamable.galatea.Buffer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

final class Parser {

    private static final String LIMIT_CHARS = ",}]";
    private static final Pattern NUMBER =
            Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");
    private static final Pattern NULL = Pattern.compile("null");
    private static final Pattern BOOLEAN = Pattern.compile("true|false");
    private static final char COMMA = ',';
    private static final char COLON = ':';

    private final Cursor cursor;

    Parser(final String source) {
        this.cursor = new Cursor(source);
    }

    private static boolean isLimitChar(final char c) {
        return Character.isWhitespace(c) || (0 <= LIMIT_CHARS.indexOf(c));
    }

    Json.Value parse() {
        cursor.skipWhitespace();
        final Json.Value result = parseValue();
        cursor.failIfMore();
        return result;
    }

    private Json.Value parseValue() {
        final Json.Value result = parseValue(cursor.peek());
        cursor.skipWhitespace();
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
        cursor.expect('{')
              .skipWhitespace();
        final Map<String, Json.Value> stage = new LinkedHashMap<>();
        if (cursor.hasMore() && '}' == cursor.peek()) {
            cursor.skip();
        } else {
            parseObjectBody(stage);
            cursor.expect('}');
        }
        return Json.value(stage);
    }

    private void parseObjectBody(final Map<? super String, ? super Json.Value> stage) {
        char next = cursor.hasMore() ? COMMA : 0;
        while (COMMA == next) {
            parseMember(stage);
            next = cursor.peek();
            if (COMMA == next) {
                cursor.skip()
                      .skipWhitespace();
            }
        }
    }

    private void parseMember(final Map<? super String, ? super Json.Value> stage) {
        final Json.Value next = parseValue();
        if (next.isString()) {
            final String name = next.asString();
            cursor.expect(COLON)
                  .skipWhitespace();
            final Json.Value value = parseValue();
            stage.put(name, value);
        } else {
            throw new IllegalArgumentException(
                    "expected a value of type %s - but was %s".formatted(Json.Type.STRING, next.type()));
        }
    }

    private Json.Value parseArray() {
        cursor.expect('[').skipWhitespace();
        final Buffer<Json.Value> buffer = Buffer.empty();
        if (cursor.hasMore() && ']' == cursor.peek()) {
            cursor.skip();
        } else {
            parseArrayBody(buffer);
            cursor.expect(']');
        }
        return Json.value(FinalList.by(buffer));
    }

    private void parseArrayBody(final Buffer<? super Json.Value> buffer) {
        char next = cursor.hasMore() ? COMMA : 0;
        while (COMMA == next) {
            buffer.add(parseValue());
            next = cursor.peek();
            if (COMMA == next) {
                cursor.skip()
                      .skipWhitespace();
            }
        }
    }

    private Json.Value parseString() {
        return Json.value(StringLiteral.parse(cursor));
    }

    @SuppressWarnings("SameReturnValue")
    private Json.Value parseNull() {
        final String candidate = cursor.peekUntil(Parser::isLimitChar);
        if (NULL.matcher(candidate).matches()) {
            cursor.skip(candidate.length());
            return Json.NULL;
        }
        throw new IllegalArgumentException(
                "expected null - but was %s".formatted(candidate));
    }

    private Json.Value parseBoolean() {
        final String candidate = cursor.peekUntil(Parser::isLimitChar);
        if (BOOLEAN.matcher(candidate).matches()) {
            cursor.skip(candidate.length());
            return Json.value("true".equals(candidate));
        }
        throw new IllegalArgumentException("expected one of {true, false} - but was %s".formatted(candidate));
    }

    private Json.Value parseNumber() {
        final String candidate = cursor.peekUntil(Parser::isLimitChar);
        if (NUMBER.matcher(candidate).matches()) {
            final BigDecimal number = new BigDecimal(candidate);
            cursor.skip(candidate.length());
            return Json.value(number);
        }
        throw new IllegalArgumentException("expected Json number - but was %s".formatted(candidate));
    }
}
