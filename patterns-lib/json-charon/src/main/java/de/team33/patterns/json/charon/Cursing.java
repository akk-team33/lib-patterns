package de.team33.patterns.json.charon;

import java.util.function.Supplier;
import java.util.regex.Pattern;

class Cursing {

    private final Cursor cursor;

    Cursing(final Cursor cursor) {
        this.cursor = cursor;
    }

    final Cursor cursor() {
        return cursor;
    }

    /**
     * Returns <em>this</em> {@link Cursing}.
     */
    @SuppressWarnings("UnusedReturnValue")
    final Cursing failIfMore() {
        if (cursor.hasMore()) {
            throw fault("expected end of source text").get();
        } else {
            return this;
        }
    }

    final char peek() {
        return cursor.peek(Patterns.ANY_CHAR)
                     .orElseThrow(fault("expected any character"))
                     .charAt(0);
    }

    /**
     * Returns <em>this</em> {@link Cursing}.
     */
    final Cursing expect(final char expected) {
        final Pattern pattern = Pattern.compile(Pattern.quote(Character.toString(expected)));
        return cursor.next(pattern)
                     .map(ignored -> this)
                     .orElseThrow(fault("expected '%c'".formatted(expected)));
    }

    final Supplier<IllegalArgumentException> fault(final String expectation) {
        return () -> {
            final Cursor.Position position = cursor.position();
            return new IllegalArgumentException(("%s - but was '%s'%n%n" +
                                                 "    line:   %d%n" +
                                                 "    column: %d%n").formatted(expectation,
                                                                               subtext(),
                                                                               position.rowIndex() + 1,
                                                                               position.colIndex()));
        };
    }

    @SuppressWarnings("MagicNumber")
    private String subtext() {
        final String subtext = cursor.tail();
        return subtext.length() < 17 ? subtext : subtext.substring(0, 12) + " ...";
    }
}
