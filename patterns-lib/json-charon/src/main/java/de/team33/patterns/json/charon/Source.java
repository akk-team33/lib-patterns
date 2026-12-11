package de.team33.patterns.json.charon;

import java.util.function.Supplier;
import java.util.regex.Pattern;

@SuppressWarnings("ClassCanBeRecord")
class Source {

    private static final Pattern SUBTEXT_17 = Pattern.compile(".{0,17}");
    private static final Pattern WHITESPACE = Pattern.compile("\\s*");

    private final Cursor cursor;

    Source(final String text) {
        this(text, 0);
    }

    private Source(final String text, final int index) {
        this.cursor = new Cursor(text).skip(index);
    }

    final Cursor cursor() {
        return cursor;
    }

    final int index() {
        return cursor.index();
    }

    final boolean hasMore() {
        return cursor.hasNext();
    }

    final Supplier<IllegalArgumentException> fail(final String prefix) {
        return () -> new IllegalArgumentException(failMessage(prefix));
    }

    private String failMessage(final String prefix) {
        final Cursor.Position pos = cursor.position();
        return ("%s%n%n" +
                "    found:  %s%n" +
                "    line:   %d%n" +
                "    column: %d%n").formatted(prefix, subtext(), pos.rowIndex() + 1, pos.colIndex());
    }

    @SuppressWarnings("MagicNumber")
    private String subtext() {
        final String result = cursor.peek(SUBTEXT_17).orElse("");
        return result.length() < 17 ? result : result.substring(0, 12) + " ...";
    }

    /**
     * Returns <em>this</em> {@link Source}.
     */
    @SuppressWarnings("UnusedReturnValue")
    final Source failIfMore() {
        if (hasMore()) {
            throw new IllegalArgumentException(failMessage("expected end of source text"));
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
            throw new IllegalArgumentException(failMessage("unexpected end of source text"));
        }
    }

    final char peek() {
        return cursor.peek()
                     .orElseThrow(fail("unexpected end of source text"))
                     .charAt(0);
    }

    final String peek(final Pattern pattern) {
        return cursor.peek(pattern).orElse(null);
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
            throw new IllegalArgumentException(failMessage("expected '%c'".formatted(c)));
        }
    }
}
