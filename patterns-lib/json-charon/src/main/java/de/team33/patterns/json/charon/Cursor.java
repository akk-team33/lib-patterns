package de.team33.patterns.json.charon;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Cursor {

    private final String text;
    private int index;

    Cursor(final String text) {
        this.text = Objects.requireNonNull(text, "<text> must not be <null>");
        this.index = 0;
    }

    final int index() {
        return index;
    }

    final boolean hasNext() {
        return index < text.length();
    }

    final Optional<String> next(final Pattern pattern) {
        return peek(pattern).map(result -> {
            skip(result.length());
            return result;
        });
    }

    final Optional<String> peek(final Pattern pattern) {
        final Matcher matcher = pattern.matcher(text.substring(index));
        return Optional.ofNullable(matcher.lookingAt() ? matcher.group() : null);
    }

    final Cursor skip(final int delta) {
        final int nextIndex = index + delta;
        if (0 <= nextIndex && nextIndex <= text.length()) {
            index = nextIndex;
            return this;
        }
        throw new IndexOutOfBoundsException(("Index would be out of bounds:%n%n" +
                                             "    index:  %d%n" +
                                             "    delta:  %d%n" +
                                             "    length: %d%n").formatted(index, delta, text.length()));
    }

    final String tail() {
        return text.substring(index);
    }
}
