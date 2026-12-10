package de.team33.patterns.json.charon;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.streamable.galatea.Buffer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

final class Parser extends Cursing {

    private static final char COMMA = ',';
    private static final char COLON = ':';
    private static final String MISSING_VALUE = "expected one of {null, Boolean, Number, String, Array, Object}";

    Parser(final String text) {
        super(new Cursor(text));
    }

    Json.Value parse() {
        cursor().next(Patterns.WHITESPACE);
        final Json.Value result = parseValue();
        failIfMore();
        return result;
    }

    private Json.Value parseValue() {
        final char next = cursor().peek(Patterns.START_VALUE)
                                  .orElseThrow(fault(MISSING_VALUE))
                                  .charAt(0);
        final Json.Value result = parseValue(next);
        cursor().next(Patterns.WHITESPACE);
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
        expect('{').cursor().next(Patterns.WHITESPACE);
        final Map<String, Json.Value> stage = new LinkedHashMap<>();
        if (cursor().hasMore() && '}' == peek()) {
            cursor().skip(1);
        } else {
            parseObjectBody(stage);
            expect('}');
        }
        return Json.value(stage);
    }

    private void parseObjectBody(final Map<? super String, ? super Json.Value> stage) {
        char next = cursor().hasMore() ? COMMA : 0;
        while (COMMA == next) {
            parseMember(stage);
            next = peek();
            if (COMMA == next) {
                cursor().skip(1).next(Patterns.WHITESPACE);
            }
        }
    }

    private void parseMember(final Map<? super String, ? super Json.Value> stage) {
        final Json.Value next = parseValue();
        if (next.isString()) {
            final String name = next.asString();
            expect(COLON).cursor().next(Patterns.WHITESPACE);
            final Json.Value value = parseValue();
            stage.put(name, value);
        } else {
            throw new IllegalArgumentException(
                    "expected a value of type %s - but was %s".formatted(Json.Type.STRING, next.type()));
        }
    }

    private Json.Value parseArray() {
        expect('[').cursor().next(Patterns.WHITESPACE);
        final Buffer<Json.Value> buffer = Buffer.empty();
        if (cursor().hasMore() && ']' == peek()) {
            cursor().skip(1);
        } else {
            parseArrayBody(buffer);
            expect(']');
        }
        return Json.value(FinalList.by(buffer));
    }

    private void parseArrayBody(final Buffer<? super Json.Value> buffer) {
        char next = cursor().hasMore() ? COMMA : 0;
        while (COMMA == next) {
            buffer.add(parseValue());
            next = peek();
            if (COMMA == next) {
                cursor().skip(1).next(Patterns.WHITESPACE);
            }
        }
    }

    private Json.Value parseString() {
        return Json.value(StringLiteral.parse(cursor()));
    }

    @SuppressWarnings("SameReturnValue")
    private Json.Value parseNull() {
        cursor().next(Patterns.NULL).orElseThrow(fault("expected null"));
        return Json.NULL;
    }

    private Json.Value parseBoolean() {
        final String candidate = cursor().next(Patterns.BOOLEAN).orElseThrow(fault("expected one of {true, false}"));
        return Json.value("true".equals(candidate));
    }

    private Json.Value parseNumber() {
        final String candidate = cursor().next(Patterns.NUMBER).orElseThrow(fault("expected Json number"));
        return Json.value(new BigDecimal(candidate));
    }
}
