package de.team33.patterns.json.charon;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.collection.mneme.FinalMap;
import de.team33.patterns.cursor.alpha.Cursor;
import de.team33.patterns.streamable.galatea.Buffer;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

final class Parser extends ParserBase {

    private static final Pattern WHITESPACE = Pattern.compile("\\s*");
    private static final Pattern NUMBER = Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");
    private static final Pattern NULL = Pattern.compile("null");
    private static final Pattern BOOLEAN = Pattern.compile("true|false");
    private static final Pattern START_VALUE = Pattern.compile("[{\\[\"ntf0-9-]");
    private static final char COMMA = ',';
    private static final char COLON = ':';
    private static final char LEFT_CRL_BRACKET = '{';
    private static final char RIGHT_CRL_BRACKET = '}';
    private static final char LEFT_SQR_BRACKET = '[';
    private static final char RIGHT_SQR_BRACKET = ']';
    private static final String EXPECTED_JSON_VALUE =
            "expected JSON value: one of {null, BOOLEAN, NUMBER, STRING, ARRAY, OBJECT}";

    Parser(final String source) {
        super(new Cursor(source));
    }

    Json.Value parse() throws ParseException {
        skipWhitespace();
        final Json.Value result = parseValue();
        peekEtx();
        return result;
    }

    private Json.Value parseValue() throws ParseException {
        final Json.Value result = parseValue(peekStartValue());
        skipWhitespace();
        return result;
    }

    private Json.Value parseValue(final char next) throws ParseException {
        return switch (next) {
            case LEFT_CRL_BRACKET -> parseObject();
            case LEFT_SQR_BRACKET -> parseArray();
            case '"' -> parseString();
            case 'n' -> parseNull();
            case 't', 'f' -> parseBoolean();
            default -> parseNumber();
        };
    }

    private Json.Value parseObject() throws ParseException {
        skipOrFail(LEFT_CRL_BRACKET).skipWhitespace();
        final Map<String, Json.Value> stage = parseObjectBody();
        skipOrFail(RIGHT_CRL_BRACKET);
        return Json.value(stage);
    }

    private Map<String, Json.Value> parseObjectBody() throws ParseException {
        final Buffer<Map.Entry<String, Json.Value>> buffer = Buffer.empty();
        for (char next = commaIfNot(RIGHT_CRL_BRACKET); next == COMMA; next = commaIfNext()) {
            buffer.add(parseMember());
        }
        return FinalMap.by(buffer);
    }

    private Map.Entry<String, Json.Value> parseMember() throws ParseException {
        final Json.Value next = parseString();
        final String name = next.asString();
        skipWhitespace().skipOrFail(COLON).skipWhitespace();
        final Json.Value value = parseValue();
        return Map.entry(name, value);
    }

    private Json.Value parseArray() throws ParseException {
        skipOrFail(LEFT_SQR_BRACKET).skipWhitespace();
        final List<Json.Value> stage = parseArrayBody();
        skipOrFail(RIGHT_SQR_BRACKET);
        return Json.value(stage);
    }

    private List<Json.Value> parseArrayBody() throws ParseException {
        final Buffer<Json.Value> buffer = Buffer.empty();
        for (char next = commaIfNot(RIGHT_SQR_BRACKET); next == COMMA; next = commaIfNext()) {
            buffer.add(parseValue());
        }
        return FinalList.by(buffer);
    }

    private Json.Value parseString() throws ParseException {
        final Cursor.State state = cursor().state();
        try {
            return Json.value(StringLiteral.parse(cursor()));
        } catch (final ParseException e) {
            throw new ParseException("expected JSON string literal", state, e);
        }
    }

    @SuppressWarnings("SameReturnValue")
    private Json.Value parseNull() throws ParseException {
        if (skip(NULL)) {
            return Json.NULL;
        } else {
            throw report("expected JSON null").get();
        }
    }

    private Json.Value parseBoolean() throws ParseException {
        return next(BOOLEAN).map(next -> Json.value("true".equals(next)))
                            .orElseThrow(report("expected JSON boolean"));
    }

    private Json.Value parseNumber() throws ParseException {
        return next(NUMBER).map(BigDecimal::new)
                           .map(Json::value)
                           .orElseThrow(report("expected JSON number"));
    }

    private void peekEtx() throws ParseException {
        if (hasNext()) {
            throw report("expected end of text [␃]").get();
        }
    }

    private char peekStartValue() throws ParseException {
        return peek(START_VALUE)
                .orElseThrow(report(EXPECTED_JSON_VALUE))
                .charAt(0);
    }

    private char commaIfNot(final char end) {
        return hasNext(end) ? end : COMMA;
    }

    private char commaIfNext() throws ParseException {
        if (skip(COMMA)) {
            skipWhitespace();
            return COMMA;
        }
        return peek();
    }

    private Parser skipWhitespace() {
        skip(WHITESPACE);
        return this;
    }

    private Parser skipOrFail(final char token) throws ParseException {
        if (skip(token)) {
            return this;
        } else {
            throw reportBy(token).get();
        }
    }
}
