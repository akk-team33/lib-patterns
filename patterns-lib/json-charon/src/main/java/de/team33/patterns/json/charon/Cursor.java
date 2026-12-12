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

    /**
     * Determines whether <em>this</em> cursor currently provides at least one next character.
     */
    final boolean hasNext() {
        return index < text.length();
    }

    /**
     * Determines whether <em>this</em> cursor currently provides the given <em>token</em>.
     */
    final boolean hasNext(final char token) {
        return hasNext(Character.toString(token));
    }

    /**
     * Determines whether <em>this</em> cursor currently provides the given <em>token</em>.
     */
    final boolean hasNext(final String token) {
        return hasNext(pattern(token));
    }

    /**
     * Determines whether <em>this</em> cursor currently provides a token that matches the given <em>pattern</em>.
     */
    final boolean hasNext(final Pattern pattern) {
        return nextMatcher(pattern).lookingAt();
    }

    /**
     * Returns an optional string that contains the next single character currently provided by <em>this</em> cursor.
     * <p>
     * Returns {@link Optional#empty()} if no character is currently provided, in other words if not {@link #hasNext()}.
     * <p>
     * If the result {@linkplain Optional#isPresent() is present}, the index position of <em>this</em> cursor
     * is set immediately behind the found fragment within the underlying text.
     */
    final Optional<String> next() {
        return next(SINGLE_CHAR);
    }

    /**
     * Returns an optional string that contains the next single character currently provided by <em>this</em> cursor
     * that equals the given <em>token</em>.
     * <p>
     * Returns {@link Optional#empty()} if no such character is currently provided,
     * in other words if not {@link #hasNext(char) hasNext(token)}.
     * <p>
     * If the result {@linkplain Optional#isPresent() is present}, the index position of <em>this</em> cursor
     * is set immediately behind the found fragment within the underlying text.
     */
    final Optional<String> next(final char token) {
        return next(Character.toString(token));
    }

    /**
     * Returns an optional string that contains the next fragment currently provided by <em>this</em> cursor
     * that equals the given <em>token</em>.
     * <p>
     * Returns {@link Optional#empty()} if no such fragment is currently provided,
     * in other words if not {@link #hasNext(String) hasNext(token)}.
     * <p>
     * If the result {@linkplain Optional#isPresent() is present}, the index position of <em>this</em> cursor
     * is set immediately behind the found fragment within the underlying text.
     */
    final Optional<String> next(final String token) {
        return next(pattern(token));
    }

    /**
     * Returns an optional string that contains the next fragment currently provided by <em>this</em> cursor
     * that matches the given <em>pattern</em>.
     * <p>
     * Returns {@link Optional#empty()} if no such fragment is currently provided,
     * in other words if not {@link #hasNext(Pattern) hasNext(pattern)}.
     * <p>
     * If the result {@linkplain Optional#isPresent() is present}, the index position of <em>this</em> cursor
     * is set immediately behind the found fragment within the underlying text.
     */
    final Optional<String> next(final Pattern pattern) {
        return peek(pattern).map(result -> {
            skip(result.length());
            return result;
        });
    }

    /**
     * Returns an optional string that contains the next single character currently provided by <em>this</em> cursor.
     * <p>
     * Returns {@link Optional#empty()} if no character is currently provided, in other words if not {@link #hasNext()}.
     * <p>
     * In any case this method does not modify <em>this</em> cursor, and in particular,
     * it does not change its index position.
     */
    final Optional<String> peek() {
        return peek(SINGLE_CHAR);
    }

    /**
     * Returns an optional string that contains the next single character currently provided by <em>this</em> cursor
     * that equals the given <em>token</em>.
     * <p>
     * Returns {@link Optional#empty()} if no such character is currently provided,
     * in other words if not {@link #hasNext(char) hasNext(token)}.
     * <p>
     * In any case this method does not modify <em>this</em> cursor, and in particular,
     * it does not change its index position.
     */
    final Optional<String> peek(final char token) {
        return peek(Character.toString(token));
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

    /**
     * Returns <em>this</em> cursor as {@link Optional} if the next fragment currently provided by <em>this</em> cursor
     * equals the given <em>token</em>.
     * <p>
     * Returns {@link Optional#empty()} if no such fragment is currently provided,
     * in other words if not {@link #hasNext(String) hasNext(token)}.
     * <p>
     * If the result {@linkplain Optional#isPresent() is present}, the index position of <em>this</em> cursor
     * is set immediately behind the found fragment within the underlying text.
     */
    final Optional<Cursor> skip(final char token) {
        return skip(Character.toString(token));
    }

    /**
     * Returns <em>this</em> cursor as {@link Optional} if the next fragment currently provided by <em>this</em> cursor
     * equals the given <em>token</em>.
     * <p>
     * Returns {@link Optional#empty()} if no such fragment is currently provided,
     * in other words if not {@link #hasNext(String) hasNext(token)}.
     * <p>
     * If the result {@linkplain Optional#isPresent() is present}, the index position of <em>this</em> cursor
     * is set immediately behind the found fragment within the underlying text.
     */
    final Optional<Cursor> skip(final String token) {
        return skip(pattern(token));
    }

    /**
     * Returns <em>this</em> cursor as {@link Optional} if the next fragment currently provided by <em>this</em> cursor
     * matches the given <em>pattern</em>.
     * <p>
     * Returns {@link Optional#empty()} if no such fragment is currently provided,
     * in other words if not {@link #hasNext(Pattern) hasNext(pattern)}.
     * <p>
     * If the result {@linkplain Optional#isPresent() is present}, the index position of <em>this</em> cursor
     * is set immediately behind the found fragment within the underlying text.
     */
    final Optional<Cursor> skip(final Pattern pattern) {
        return Optional.ofNullable(skip(nextMatcher(pattern)));
    }

    @SuppressWarnings("ReturnOfNull")
    private Cursor skip(final Matcher matcher) {
        if (matcher.lookingAt()) {
            index = matcher.end();
            return this;
        } else {
            return null;
        }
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
