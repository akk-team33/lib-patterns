package de.team33.patterns.json.charon;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Cursor {

    private static final Pattern LINE_BREAK = Pattern.compile("\\r\\n?|\\n");
    private static final Pattern SINGLE_CHAR = Pattern.compile(".");

    private static Pattern pattern(final String token) {
        return Pattern.compile(Pattern.quote(token));
    }

    private final String text;
    private int index;

    Cursor(final String text) {
        this.text = Objects.requireNonNull(text, "text must not be null");
        this.index = 0;
    }

    final String text() {
        return text;
    }

    final int index() {
        return index;
    }

    final boolean hasNext() {
        return index < text.length();
    }

    final boolean hasNext(final String token) {
        return hasNext(pattern(token));
    }

    final boolean hasNext(final Pattern pattern) {
        return nextMatcher(pattern).lookingAt();
    }

    final Optional<String> next() {
        return next(SINGLE_CHAR);
    }

    final Optional<String> next(final String token) {
        return next(pattern(token));
    }

    final Optional<String> next(final Pattern pattern) {
        return peek(pattern).map(result -> {
            skip(result.length());
            return result;
        });
    }

    /**
     * Returns an optional string containing a single character if available.
     * <p>
     * Returns {@link Optional#empty()} if no more characters are available.
     */
    final Optional<String> peek() {
        return peek(SINGLE_CHAR);
    }

    final Optional<String> peek(final String token) {
        return peek(pattern(token));
    }

    final Optional<String> peek(final Pattern pattern) {
        final Matcher matcher = nextMatcher(pattern);
        return Optional.ofNullable(matcher.lookingAt() ? matcher.group() : null);
    }

    /**
     * @throws IndexOutOfBoundsException if index would be out of bounds.
     */
    final Cursor skip() {
        return skip(1);
    }

    /**
     * @throws IndexOutOfBoundsException if index would be out of bounds.
     */
    final Cursor skip(final int delta) {
        final long nextIndex = (long) index + delta;
        if (0 <= nextIndex && nextIndex <= text.length()) {
            index = (int) nextIndex;
            return this;
        }
        throw new IndexOutOfBoundsException(("Index would be out of bounds:%n%n" +
                                             "    index:  %d%n" +
                                             "    delta:  %d%n" +
                                             "    length: %d%n").formatted(index, delta, text.length()));
    }

    final Cursor skip(final Pattern pattern) {
        final Matcher matcher = nextMatcher(pattern);
        if (matcher.lookingAt()) {
            index = matcher.end();
        }
        return this;
    }

    final Position position() {
        return position(LINE_BREAK.matcher(text));
    }

    private Position position(final Matcher lineBreak) {
        int rowIndex = 0;
        int lastLineEnd = 0;
        while (lineBreak.find() && lineBreak.end() <= index) {
            rowIndex += 1;
            lastLineEnd = lineBreak.end();
        }
        return new Position(rowIndex, index - lastLineEnd);
    }

    private Matcher nextMatcher(final Pattern pattern) {
        return pattern.matcher(text).region(index, text.length());
    }

    record Position(int rowIndex, int colIndex) {}
}
