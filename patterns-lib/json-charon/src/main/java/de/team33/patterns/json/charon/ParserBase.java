package de.team33.patterns.json.charon;

class ParserBase {

    private static final String EXPECTED_MORE = "expected at least one more character";
    private final Cursor cursor;

    ParserBase(final Cursor cursor) {
        this.cursor = cursor;
    }

    final Cursor cursor() {
        return cursor;
    }

    final char peekOrFail() throws ParseException {
        return cursor.peek()
                     .orElseThrow(() -> new ParseException(EXPECTED_MORE, cursor))
                     .charAt(0);
    }
}
