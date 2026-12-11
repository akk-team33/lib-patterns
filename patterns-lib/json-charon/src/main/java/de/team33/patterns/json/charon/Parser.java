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
    private static final char COMMA = ',';
    private static final char COLON = ':';

    private final Cursing cursing;

    Parser(final String source) {
        this.cursing = new Cursing(source);
    }

    private Cursor cursor() {
        return cursing.cursor();
    }

    Json.Value parse() {
        cursor().skip(WHITESPACE);
        final Json.Value result = parseValue();
        cursing.failIfMore();
        return result;
    }

    private Json.Value parseValue() {
        final Json.Value result = parseValue(cursing.peek());
        cursor().skip(WHITESPACE);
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
        cursing.expect('{')
               .cursor().skip(WHITESPACE);
        final Map<String, Json.Value> stage = new LinkedHashMap<>();
        if (cursing.hasMore() && '}' == cursing.peek()) {
            cursing.skip();
        } else {
            parseObjectBody(stage);
            cursing.expect('}');
        }
        return Json.value(stage);
    }

    private void parseObjectBody(final Map<? super String, ? super Json.Value> stage) {
        char next = cursing.hasMore() ? COMMA : 0;
        while (COMMA == next) {
            parseMember(stage);
            next = cursing.peek();
            if (COMMA == next) {
                cursor().skip()
                        .skip(WHITESPACE);
            }
        }
    }

    private void parseMember(final Map<? super String, ? super Json.Value> stage) {
        final Json.Value next = parseValue();
        if (next.isString()) {
            final String name = next.asString();
            cursing.expect(COLON)
                   .cursor().skip(WHITESPACE);
            final Json.Value value = parseValue();
            stage.put(name, value);
        } else {
            throw new IllegalArgumentException(
                    "expected a value of type %s - but was %s".formatted(Json.Type.STRING, next.type()));
        }
    }

    private Json.Value parseArray() {
        cursing.expect('[')
               .cursor().skip(WHITESPACE);
        final Buffer<Json.Value> buffer = Buffer.empty();
        if (cursing.hasMore() && ']' == cursing.peek()) {
            cursing.skip();
        } else {
            parseArrayBody(buffer);
            cursing.expect(']');
        }
        return Json.value(FinalList.by(buffer));
    }

    private void parseArrayBody(final Buffer<? super Json.Value> buffer) {
        char next = cursing.hasMore() ? COMMA : 0;
        while (COMMA == next) {
            buffer.add(parseValue());
            next = cursing.peek();
            if (COMMA == next) {
                cursor().skip()
                        .skip(WHITESPACE);
            }
        }
    }

    private Json.Value parseString() {
        return Json.value(StringLiteral.parse(cursing));
    }

    @SuppressWarnings("SameReturnValue")
    private Json.Value parseNull() {
        return cursor().next(NULL)
                       .map(next -> Json.NULL)
                       .orElseThrow(cursing.fail("expected null"));
    }

    private Json.Value parseBoolean() {
        return cursor().next(BOOLEAN)
                       .map(next -> Json.value("true".equals(next)))
                       .orElseThrow(cursing.fail("expected JSON boolean - one of {true, false}"));
    }

    private Json.Value parseNumber() {
        return cursor().next(NUMBER)
                       .map(BigDecimal::new)
                       .map(Json::value)
                       .orElseThrow(cursing.fail("expected JSON number"));
    }
}
