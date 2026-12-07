package de.team33.patterns.json.charon;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Source {

    private final String text;
    private int index;

    Source(final String text) {
        this(text, 0);
    }

    private Source(final String text, final int index) {
        this.text = Objects.requireNonNull(text);
        this.index = index;
    }

    final int index() {
        return index;
    }

    final boolean hasMore() {
        return index < text.length();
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
            throw new IllegalArgumentException("reached end of source text at index %d".formatted(index));
        }
    }

    final char peek() {
        return failIfEOT().text.charAt(index);
    }

    final Optional<String> read(final Pattern pattern) {
        final Matcher matcher = pattern.matcher(text.substring(index));
        if (matcher.lookingAt()) {
            final String result = matcher.group();
            index += result.length();
            return Optional.of(result);
        } else {
            return Optional.empty();
        }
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
        final int next = index + offset;
        if ((0 <= next) && (next <= text.length())) {
            index = next;
        } else {
            throw new IllegalArgumentException("reached end of source text at index %d".formatted(index));
        }
        return this;
    }

    /**
     * Returns <em>this</em> {@link Source}.
     */
    final Source expect(final char expected) {
        final char c = failIfEOT().peek();
        if (expected == c) {
            return skip();
        } else {
            throw new IllegalArgumentException(
                    "expected '%c' - but was '%c' at index %d".formatted(expected, c, index));
        }
    }

    /**
     * Returns <em>this</em> {@link Source}.
     */
    @SuppressWarnings("UnusedReturnValue")
    final Source skipWhitespace() {
        while (hasMore() && Character.isWhitespace(peek())) {
            skip();
        }
        return this;
    }

    final String peekUntil(final CharPredicate predicate) {
        final Source fork = fork();
        while (fork.hasMore() && !predicate.test(fork.peek())) {
            fork.skip();
        }
        return text.substring(index, fork.index);
    }

    private Source fork() {
        return new Source(text, index);
    }

    final Supplier<IllegalArgumentException> fail(final String expectation) {
        return () -> new IllegalArgumentException(("%s - but was ...%n%n" +
                                                   "    found: %s%n" +
                                                   "    index: %d%n").formatted(expectation, subtext(), index));
    }

    @SuppressWarnings("MagicNumber")
    private String subtext() {
        final String subtext = text.substring(index, Integer.min(text.length(), index + 17));
        return subtext.length() < 17 ? subtext : subtext.substring(0, 12) + " ...";
    }

    @FunctionalInterface
    interface CharPredicate {

        boolean test(char c);
    }
}
