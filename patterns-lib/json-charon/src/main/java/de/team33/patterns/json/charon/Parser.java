package de.team33.patterns.json.charon;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.streamable.galatea.Buffer;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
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
    private static final String EXPECTED_JSON_VALUE =
            "expected JSON value: one of {null, BOOLEAN, NUMBER, STRING, ARRAY, OBJECT}";

    Parser(final String source) {
        super(new Cursor(source));
    }

    Json.Value parse() throws ParseException {
        skip(WHITESPACE);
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

    private Json.Value parseValue() throws ParseException {
        final Json.Value result = parseValue(peekStartValue());
        skip(WHITESPACE);
        return result;
    }

    private Json.Value parseValue(final char next) throws ParseException {
        return switch (next) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 'n' -> parseNull();
            case 't', 'f' -> parseBoolean();
            default -> parseNumber();
        };
    }

    private Json.Value parseObject() throws ParseException {
        skip('{').skip(WHITESPACE);
        final Map<String, Json.Value> stage = new LinkedHashMap<>();
        if (!cursor().hasNext('}')) {
            parseObjectBody(stage);
        }
        skip('}');
        return Json.value(stage);
    }

    private void parseObjectBody(final Map<? super String, ? super Json.Value> stage) throws ParseException {
        char next = cursor().hasNext() ? COMMA : 0;
        while (COMMA == next) {
            parseMember(stage);
            next = peek();
            if (COMMA == next) {
                skip().skip(WHITESPACE);
            }
        }
    }

    private void parseMember(final Map<? super String, ? super Json.Value> stage) throws ParseException {
        final Json.Value next = parseString();
        skip(WHITESPACE);
        final String name = next.asString();
        skip(COLON).skip(WHITESPACE);
        final Json.Value value = parseValue();
        stage.put(name, value);
    }

    private Json.Value parseArray() throws ParseException {
        final Buffer<Json.Value> buffer = Buffer.empty();
        skip('[').skip(WHITESPACE);
        if (!cursor().hasNext(']')) {
            parseArrayBody(buffer);
        }
        skip(']');
        return Json.value(FinalList.by(buffer));
    }

    private void parseArrayBody(final Buffer<? super Json.Value> buffer) throws ParseException {
        char next = cursor().hasNext() ? COMMA : 0;
        while (COMMA == next) {
            buffer.add(parseValue());
            next = peek();
            if (COMMA == next) {
                skip().skip(WHITESPACE);
            }
        }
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
}
