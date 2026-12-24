package de.team33.patterns.cursor.alpha;

import java.util.Optional;

/**
 * Represents the result of a cursor query operation.
 */
public abstract class Match {

    private final int start;
    private final int end;

    Match(final int start, final int end) {
        this.start = start;
        this.end = end;
    }

    private String subText() {
        return text().substring(start, end);
    }

    abstract String text();

    final int start() {
        return start;
    }

    final int end() {
        return end;
    }

    /**
     * Determines whether <em>this</em> match is real.
     */
    public abstract boolean isReal();

    /**
     * Determines whether <em>this</em> match is real
     * and, if so, relocates the underlying cursor to the position immediately behind that match.
     */
    public abstract boolean skip();

    /**
     * Returns the matching character sequence as an {@link Optional} {@link String} if <em>this</em> match is real.
     * <p>
     * Otherwise, returns {@link Optional#empty()}.
     */
    public final Optional<String> peek() {
        return Optional.ofNullable(isReal() ? subText() : null);
    }

    /**
     * Returns the matching character sequence as an {@link Optional} {@link String} if <em>this</em> match is real
     * and, if so, relocates the underlying cursor to the position immediately behind that match.
     * <p>
     * Otherwise, returns {@link Optional#empty()}.
     */
    public final Optional<String> take() {
        return Optional.ofNullable(skip() ? subText() : null);
    }
}
