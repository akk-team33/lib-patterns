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

    final ParserBase skip() throws CursorException {
        if (cursor.skip()) {
            return this;
        } else {
            throw new CursorException(EXPECTED_MORE, cursor);
        }
    }

    final ParserBase skip(final char token) throws CursorException {
        if (cursor.skip(token)) {
            return this;
        } else {
            throw new CursorException("expected '%c'".formatted(token), cursor);
        }
    }

    @SuppressWarnings("UnusedReturnValue")
    final ParserBase skip(final Pattern pattern) throws CursorException {
        if (cursor.skip(pattern)) {
            return this;
        } else {
            throw new CursorException("expected '%s'".formatted(pattern), cursor);
        }
    }

    final char peek() throws CursorException {
        return cursor.peek()
                     .orElseThrow(() -> new CursorException(EXPECTED_MORE, cursor))
                     .charAt(0);
    }
}
