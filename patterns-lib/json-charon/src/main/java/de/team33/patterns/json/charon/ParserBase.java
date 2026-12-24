package de.team33.patterns.json.charon;

import de.team33.patterns.cursor.alpha.Cursor;

import java.util.Optional;
import java.util.function.Supplier;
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

    final boolean hasNext() {
        return cursor.match().hasNext();
    }

    final boolean hasNext(final char token) {
        return cursor.match(token).hasNext();
    }

    final char peek() throws ParseException {
        return cursor.match().peek()
                     .orElseThrow(report(EXPECTED_MORE))
                     .charAt(0);
    }

    final Optional<String> peek(final Pattern pattern) {
        return cursor.match(pattern).peek();
    }

    final boolean skip(final char token) {
        return cursor.match(token).skip();
    }

    final boolean skip(final Pattern pattern) {
        return cursor.match(pattern).skip();
    }

    final Optional<String> next(final Pattern pattern) {
        return cursor.match(pattern).next();
    }

    final Supplier<ParseException> reportBy(final char token) {
        return () -> new ParseException("expected '%c'".formatted(token), cursor);
    }

    final Supplier<ParseException> reportBy(final Pattern pattern) {
        return () -> new ParseException("expected pattern <%s>".formatted(pattern), cursor);
    }

    final Supplier<ParseException> report(final String message) {
        return () -> new ParseException(message, cursor);
    }
}
