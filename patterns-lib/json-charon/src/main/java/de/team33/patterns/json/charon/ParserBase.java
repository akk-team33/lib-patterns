package de.team33.patterns.json.charon;

import java.util.regex.Pattern;

class ParserBase {

    private final Cursor cursor;

    ParserBase(final Cursor cursor) {
        this.cursor = cursor;
    }

    final Cursor cursor() {
        return cursor;
    }

    final ParserBase skip() throws CursorException {
        return cursor.skip().to(this);
    }

    final ParserBase skip(final char token) throws CursorException {
        return cursor.skip(token).to(this);
    }

    final ParserBase skip(final Pattern pattern) throws CursorException {
        return cursor.skip(pattern).to(this);
    }
}
