package de.team33.patterns.cursor.alpha;

import java.util.Optional;

public abstract class Match {

    private final int start;
    private final int end;

    Match(final int start, final int end) {
        this.start = start;
        this.end = end;
    }

    abstract String text();

    final int start() {
        return start;
    }

    final int end() {
        return end;
    }

    public abstract boolean hasNext();

    public abstract boolean skip();

    public final Optional<String> peek() {
        return Optional.ofNullable(hasNext() ? subText() : null);
    }

    public final Optional<String> next() {
        return Optional.ofNullable(skip() ? subText() : null);
    }

    private String subText() {
        return text().substring(start, end);
    }
}
