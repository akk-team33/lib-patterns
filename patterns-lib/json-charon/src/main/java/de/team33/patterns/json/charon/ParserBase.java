package de.team33.patterns.json.charon;

import java.util.regex.Pattern;

class ParserBase {

    private static final String EXPECTED_MORE = "expected at least one more character";
    private final Cursor cursor;

    ParserBase(final Cursor cursor) {
        this.cursor = cursor;
    }

    final Cursor cursor() {
        return cursor;
    }

    final ParserBase skip() throws ParseException {
        if (cursor.skip()) {
            return this;
        } else {
            throw new ParseException(EXPECTED_MORE, cursor);
        }
    }

    final ParserBase skip(final char token) throws ParseException {
        if (cursor.skip(token)) {
            return this;
        } else {
            throw new ParseException("expected '%c'".formatted(token), cursor);
        }
    }

    @SuppressWarnings("UnusedReturnValue")
    final ParserBase skip(final Pattern pattern) throws ParseException {
        if (cursor.skip(pattern)) {
            return this;
        } else {
            throw new ParseException("expected '%s'".formatted(pattern), cursor);
        }
    }

    final char peek() throws ParseException {
        return cursor.peek()
                     .orElseThrow(() -> new ParseException(EXPECTED_MORE, cursor))
                     .charAt(0);
    }
}
