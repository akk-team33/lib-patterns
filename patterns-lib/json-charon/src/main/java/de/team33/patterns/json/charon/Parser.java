package de.team33.patterns.json.charon;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.collection.mneme.FinalMap;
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
    private static final char LEFT_CRL_BRCKT = '{';
    private static final char RGHT_CRL_BRCKT = '}';
    private static final char LEFT_SQR_BRCKT = '[';
    private static final char RGHT_SQR_BRCKT = ']';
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

    private void peekEtx() throws ParseException {
        if (cursor().hasNext()) {
            throw new ParseException("expected end of text [␃]", cursor());
        }
    }

    private char peekStartValue() throws ParseException {
        return cursor().peek(START_VALUE)
                       .orElseThrow(() -> new ParseException(EXPECTED_JSON_VALUE, cursor()))
                       .charAt(0);
    }

    private char commaIfNot(final char end) {
        return cursor().hasNext(end) ? end : COMMA;
    }

    private char commaIfNext() throws ParseException {
        if (cursor().skip(COMMA)) {
            skipWhitespace();
            return COMMA;
        }
        return peekOrFail();
    }

    private Json.Value parseValue() throws ParseException {
        final Json.Value result = parseValue(peekStartValue());
        skipWhitespace();
        return result;
    }

    private Json.Value parseValue(final char next) throws ParseException {
        return switch (next) {
            case LEFT_CRL_BRCKT -> parseObject();
            case LEFT_SQR_BRCKT -> parseArray();
            case '"' -> parseString();
            case 'n' -> parseNull();
            case 't', 'f' -> parseBoolean();
            default -> parseNumber();
        };
    }

    private Json.Value parseObject() throws ParseException {
        skipOrFail(LEFT_CRL_BRCKT).skipWhitespace();
        final Map<String, Json.Value> stage = parseObjectBody();
        skipOrFail(RGHT_CRL_BRCKT);
        return Json.value(stage);
    }

    private Map<String, Json.Value> parseObjectBody() throws ParseException {
        final Buffer<Map.Entry<String, Json.Value>> buffer = Buffer.empty();
        for (char next = commaIfNot(RGHT_CRL_BRCKT); next == COMMA; next = commaIfNext()) {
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
        skipOrFail(LEFT_SQR_BRCKT).skipWhitespace();
        final List<Json.Value> stage = parseArrayBody();
        skipOrFail(RGHT_SQR_BRCKT);
        return Json.value(stage);
    }

    private List<Json.Value> parseArrayBody() throws ParseException {
        final Buffer<Json.Value> buffer = Buffer.empty();
        for (char next = commaIfNot(RGHT_SQR_BRCKT); next == COMMA; next = commaIfNext()) {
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
        if (cursor().skip(NULL)) {
            return Json.NULL;
        } else {
            throw new ParseException("expected JSON null", cursor());
        }
    }

    private Json.Value parseBoolean() throws ParseException {
        return cursor().next(BOOLEAN)
                       .map(next -> Json.value("true".equals(next)))
                       .orElseThrow(() -> new ParseException("expected JSON boolean", cursor()));
    }

    private Json.Value parseNumber() throws ParseException {
        return cursor().next(NUMBER)
                       .map(BigDecimal::new)
                       .map(Json::value)
                       .orElseThrow(() -> new ParseException("expected JSON number", cursor()));
    }

    private Parser skipWhitespace() {
        cursor().skip(WHITESPACE);
        return this;
    }

    private Parser skipOrFail(final char token) throws ParseException {
        if (cursor().skip(token)) {
            return this;
        } else {
            throw new ParseException("expected '%c'".formatted(token), cursor());
        }
    }
}
