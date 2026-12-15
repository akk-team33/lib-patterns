package de.team33.patterns.json.charon.temp;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Cursor {

    private final String text;
    private int index;

    public Cursor(final String text) {
        this(text, 0);
    }

    private Cursor(final String text, final int index) {
        this.text = Objects.requireNonNull(text);
        this.index = index;
    }

    public final int index() {
        return index;
    }

    public final boolean hasMore() {
        return index < text.length();
    }

    /**
     * Returns <em>this</em> {@link Cursor}.
     */
    @SuppressWarnings("UnusedReturnValue")
    public final Cursor failIfMore() {
        if (hasMore()) {
            throw new IllegalArgumentException(
                    "expected end of source text at index %d".formatted(index));
        }
        return this;
    }

    /**
     * Returns <em>this</em> {@link Cursor}.
     */
    public final Cursor failIfEOT() {
        if (!hasMore()) {
            throw new IllegalArgumentException(
                    "unexpected end of source text at index %d".formatted(index));
        }
        return this;
    }

    public final char peek() {
        return failIfEOT().text.charAt(index);
    }

    @SuppressWarnings("ReturnOfNull")
    public final String peek(final Pattern pattern) {
        final Matcher matcher = pattern.matcher(text.substring(index));
        return matcher.lookingAt() ? matcher.group() : null;
    }

    /**
     * Returns <em>this</em> {@link Cursor}.
     */
    public final Cursor skip() {
        return skip(1);
    }

    /**
     * Returns <em>this</em> {@link Cursor}.
     */
    public final Cursor skip(final int offset) {
        index += offset;
        return this;
    }

    /**
     * Returns <em>this</em> {@link Cursor}.
     */
    public final Cursor expect(final char expected) {
        final char c = failIfEOT().peek();
        if (expected == c) {
            return skip();
        } else {
            throw new IllegalArgumentException(
                    "expected '%c' - but was '%c' at index %d".formatted(expected, c, index));
        }
    }

    /**
     * Returns <em>this</em> {@link Cursor}.
     */
    @SuppressWarnings("UnusedReturnValue")
    public final Cursor skipWhitespace() {
        while (hasMore() && Character.isWhitespace(peek())) {
            skip();
        }
        return this;
    }

    public final String peekUntil(final CharPredicate predicate) {
        final Cursor fork = fork();
        while (fork.hasMore() && !predicate.test(fork.peek())) {
            fork.skip();
        }
        return text.substring(index, fork.index);
    }

    private Cursor fork() {
        return new Cursor(text, index);
    }

    @FunctionalInterface
    public interface CharPredicate {

        boolean test(char c);
    }
}
