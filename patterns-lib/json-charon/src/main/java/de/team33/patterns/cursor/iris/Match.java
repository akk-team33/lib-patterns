package de.team33.patterns.cursor.iris;

import java.util.Optional;

/**
 * Represents the result of a cursor's query operation.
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
     * Determines whether <em>this</em> match confirms the original cursor query conditions.
     */
    public abstract boolean fits();

    /**
     * Determines whether <em>this</em> match confirms the original cursor query conditions and, if so,
     * relocates the underlying cursor to the position immediately behind that match.
     */
    public abstract boolean skip();

    /**
     * Returns the matching character sequence as an {@link Optional} {@link String}
     * if <em>this</em> match confirms the original cursor query conditions.
     * <p>
     * Otherwise, returns {@link Optional#empty()}.
     */
    public final Optional<String> peek() {
        return Optional.ofNullable(fits() ? subText() : null);
    }

    /**
     * Returns the matching character sequence as an {@link Optional} {@link String}
     * if <em>this</em> match confirms the original cursor query conditions and, if so,
     * relocates the underlying cursor to the position immediately behind that match.
     * <p>
     * Otherwise, returns {@link Optional#empty()}.
     */
    public final Optional<String> take() {
        return Optional.ofNullable(skip() ? subText() : null);
    }
}
