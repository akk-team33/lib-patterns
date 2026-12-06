package de.team33.patterns.json.charon;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.streamable.galatea.Buffer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

final class Parser {

    private static final String LIMIT_CHARS = ",}]";
    private static final char COMMA = ',';
    private static final char COLON = ':';

    private final Source source;

    Parser(final String source) {
        this.source = new Source(source);
    }

    private static boolean isLimitChar(final char c) {
        return Character.isWhitespace(c) || (0 <= LIMIT_CHARS.indexOf(c));
    }

    Json.Value parse() {
        source.skipWhitespace();
        final Json.Value result = parseValue();
        source.failIfMore();
        return result;
    }

    private Json.Value parseValue() {
        final Json.Value result = parseValue(source.peek());
        source.skipWhitespace();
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
        source.expect('{')
              .skipWhitespace();
        final Map<String, Json.Value> stage = new LinkedHashMap<>();
        if (source.hasMore() && '}' == source.peek()) {
            source.skip();
        } else {
            parseObjectBody(stage);
            source.expect('}');
        }
        return Json.value(stage);
    }

    private void parseObjectBody(final Map<? super String, ? super Json.Value> stage) {
        char next = source.hasMore() ? COMMA : 0;
        while (COMMA == next) {
            parseMember(stage);
            next = source.peek();
            if (COMMA == next) {
                source.skip()
                      .skipWhitespace();
            }
        }
    }

    private void parseMember(final Map<? super String, ? super Json.Value> stage) {
        final Json.Value next = parseValue();
        if (next.isString()) {
            final String name = next.asString();
            source.expect(COLON)
                  .skipWhitespace();
            final Json.Value value = parseValue();
            stage.put(name, value);
        } else {
            throw new IllegalArgumentException(
                    "expected a value of type %s - but was %s".formatted(Json.Type.STRING, next.type()));
        }
    }

    private Json.Value parseArray() {
        source.expect('[').skipWhitespace();
        final Buffer<Json.Value> buffer = Buffer.empty();
        if (source.hasMore() && ']' == source.peek()) {
            source.skip();
        } else {
            parseArrayBody(buffer);
            source.expect(']');
        }
        return Json.value(FinalList.by(buffer));
    }

    private void parseArrayBody(final Buffer<? super Json.Value> buffer) {
        char next = source.hasMore() ? COMMA : 0;
        while (COMMA == next) {
            buffer.add(parseValue());
            next = source.peek();
            if (COMMA == next) {
                source.skip()
                      .skipWhitespace();
            }
        }
    }

    private Json.Value parseString() {
        return Json.value(StringLiteral.parse(source));
    }

    @SuppressWarnings("SameReturnValue")
    private Json.Value parseNull() {
        final String candidate = source.peek(Patterns.NULL)
                                       .orElseThrow(source.failing("expected null"));
        source.skip(candidate.length());
        return Json.NULL;
    }

    private Json.Value parseBoolean() {
        final String candidate = source.peek(Patterns.BOOLEAN)
                                       .orElseThrow(source.failing("expected one of {true, false}"));
        source.skip(candidate.length());
        return Json.value("true".equals(candidate));
    }

    private Json.Value parseNumber() {
        final String candidate = source.peek(Patterns.NUMBER)
                                       .orElseThrow(source.failing("expected Json number"));
        final BigDecimal number = new BigDecimal(candidate);
        source.skip(candidate.length());
        return Json.value(number);
    }
}
