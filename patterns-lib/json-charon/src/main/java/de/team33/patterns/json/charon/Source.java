package de.team33.patterns.json.charon;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.regex.Pattern;

class Source {

    private final Cursor cursor;

    Source(final String text) {
        this(new Cursor(text));
    }

    private Source(final Cursor cursor) {
        this.cursor = cursor;
    }

    final int index() {
        return cursor.index();
    }

    final boolean hasMore() {
        return cursor.hasNext();
    }

    /**
     * Returns <em>this</em> {@link Source}.
     */
    @SuppressWarnings("UnusedReturnValue")
    final Source failIfMore() {
        if (hasMore()) {
            throw fail("expected end of source text").get();
        } else {
            return this;
        }
    }

    /**
     * Returns <em>this</em> {@link Source}.
     */
    final Source failIfEOT() {
        if (hasMore()) {
            return this;
        } else {
            throw new IllegalArgumentException("reached end of source text at index %d".formatted(cursor.index()));
        }
    }

    final char peek() {
        failIfEOT();
        return cursor.peek(Patterns.ANY_CHAR).orElseThrow()
                     .charAt(0);
    }

    final Optional<String> read(final Pattern pattern) {
        return cursor.next(pattern);
    }

    /**
     * Returns <em>this</em> {@link Source}.
     */
    final Source skip() {
        return skip(1);
    }

    /**
     * Returns <em>this</em> {@link Source}.
     */
    final Source skip(final int offset) {
        cursor.skip(offset);
        return this;
    }

    /**
     * Returns <em>this</em> {@link Source}.
     */
    final Source expect(final char expected) {
        final char c = peek();
        if (expected == c) {
            return skip();
        } else {
            throw new IllegalArgumentException(
                    "expected '%c' - but was '%c' at index %d".formatted(expected, c, cursor.index()));
        }
    }

    final Supplier<IllegalArgumentException> fail(final String expectation) {
        return () -> new IllegalArgumentException(("%s - but was ...%n%n" +
                                                   "    found: %s%n" +
                                                   "    index: %d%n").formatted(expectation, subtext(), cursor.index()));
    }

    @SuppressWarnings("MagicNumber")
    private String subtext() {
        final String subtext = cursor.tail();
        return subtext.length() < 17 ? subtext : subtext.substring(0, 12) + " ...";
    }
}
