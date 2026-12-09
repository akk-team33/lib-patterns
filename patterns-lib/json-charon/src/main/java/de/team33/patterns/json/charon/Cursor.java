package de.team33.patterns.json.charon;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static de.team33.patterns.json.charon.Patterns.LINE_BREAK;

class Cursor {

    private final String text;
    private int index;

    Cursor(final String text) {
        this.text = Objects.requireNonNull(text, "<text> must not be <null>");
        this.index = 0;
    }

    final String text() {
        return text;
    }

    final String head() {
        return text.substring(0, index);
    }

    final String tail() {
        return text.substring(index);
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
        final Matcher matcher = pattern.matcher(text)
                                       .region(index, text.length());
        return Optional.ofNullable(matcher.lookingAt() ? matcher.group() : null);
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

    record Position(int rowIndex, int colIndex) {}
}
