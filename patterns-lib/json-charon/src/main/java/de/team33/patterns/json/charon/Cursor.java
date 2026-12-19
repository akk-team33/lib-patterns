package de.team33.patterns.json.charon;

import de.team33.patterns.lazy.janus.Lazy;

import java.util.Objects;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Cursor {

    private static final Pattern LINE_BREAK = Pattern.compile("\\r\\n?|\\n");

    private final String text;
    private int index;

    Cursor(final String text) {
        this(text, 0);
    }

    private Cursor(final String text, final int index) {
        this.text = Objects.requireNonNull(text);
        this.index = index;
    }

    /**
     * Returns <em>this</em> cursor's current index.
     */
    final int index() {
        return index;
    }

    /**
     * Returns <em>this</em> cursor's current {@link State}.
     */
    final State state() {
        return new State(text, index);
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
        return hasNext() && (token == text.charAt(index));
    }

    /**
     * Returns the <em>next single character currently provided</em>* by <em>this</em> cursor
     * and sets <em>this</em> cursor's index immediately behind the found character.
     * <p>
     * *The <em>next single character currently provided</em> is the character at the cursor's current index.
     *
     * @throws CursorException if the underlying text ends prematurely.
     */
    final char next() throws CursorException {
        final char result = peek();
        index += 1;
        return result;
    }

    /**
     * Returns the <em>next fragment currently provided</em>* by <em>this</em> cursor
     * that matches the given <em>pattern</em> and sets <em>this</em> cursor's index
     * immediately behind the found fragment.
     * <p>
     * *The <em>next fragment currently provided</em> always begins at the cursor's current index.
     *
     * @throws CursorException if the <em>next fragment currently provided</em> does not match the <em>pattern</em>
     *                   or the underlying text ends prematurely.
     */
    final String next(final Pattern pattern) throws CursorException {
        final String result = peek(pattern);
        skipBy(result.length());
        return result;
    }

    /**
     * Returns the <em>next single character currently provided</em>* by <em>this</em> cursor. No side effects.
     * <p>
     * *The <em>next single character currently provided</em> is the character at the cursor's current index.
     *
     * @throws CursorException if the underlying text ends prematurely.
     */
    final char peek() throws CursorException {
        if (hasNext()) {
            return text.charAt(index);
        } else {
            throw new CursorException("expected at least one more character", state(), true);
        }
    }

    /**
     * Returns the <em>next fragment currently provided</em>* by <em>this</em> cursor
     * that matches the given <em>pattern</em>. No side effects.
     * <p>
     * *The <em>next fragment currently provided</em> always begins at the cursor's current index.
     *
     * @throws CursorException if the <em>next fragment currently provided</em> does not match the <em>pattern</em>
     *                   or the underlying text ends prematurely.
     */
    final String peek(final Pattern pattern) throws CursorException {
        return peek(nextMatcher(pattern), () -> "expected %s".formatted(pattern));
    }

    private String peek(final Matcher matcher, final Supplier<String> message) throws CursorException {
        if (matcher.lookingAt()) {
            return matcher.group();
        } else {
            throw new CursorException(message.get(), state(), matcher.hitEnd());
        }
    }

    /**
     * Moves <em>this</em> cursor's index forward by one character.
     *
     * @return <em>this</em> cursor.
     * @throws CursorException if the underlying text ends prematurely.
     */
    final Cursor skip() throws CursorException {
        return skipBy(1);
    }

    /**
     * Moves <em>this</em> cursor's index forward by <em>delta</em> characters.
     * A negative <em>delta</em> moves the index backward.
     *
     * @return <em>this</em> cursor.
     * @throws CursorException if the underlying text ends (or starts) prematurely.
     */
    final Cursor skipBy(final int delta) throws CursorException {
        return skipTo((long) index + delta, () -> "cannot skip by %d".formatted(delta));
    }

    @SuppressWarnings("ParameterHidesMemberVariable")
    private Cursor skipTo(final long index, final Supplier<String> message) throws CursorException {
        if (0 <= index && index <= text.length()) {
            this.index = (int) index;
            return this;
        } else {
            throw new CursorException(message.get(), state(), true);
        }
    }

    /**
     * Moves <em>this</em> cursor's index to the position immediately behind the <em>current text fragment</em>*,
     * which must match the given <em>token</em>.
     * <p>
     * *The <em>current text fragment</em> always begins at the cursor's current index.
     *
     * @return <em>this</em> cursor.
     * @throws CursorException if the <em>current text fragment</em> does not match the <em>token</em>
     *                   or the underlying text ends prematurely.
     */
    final Cursor skip(final char token) throws CursorException {
        final boolean hasNext = hasNext();
        if (hasNext && token == text.charAt(index)) {
            index += 1;
            return this;
        } else {
            throw new CursorException("expected '%c'".formatted(token), state(), !hasNext);
        }
    }

    /**
     * Moves <em>this</em> cursor's index to the position immediately behind the <em>current text fragment</em>*,
     * which must match the given <em>pattern</em>.
     * <p>
     * *The <em>current text fragment</em> always begins at the cursor's current index.
     *
     * @return <em>this</em> cursor.
     * @throws CursorException if the <em>current text fragment</em> does not match the <em>pattern</em>
     *                   or the underlying text ends prematurely.
     */
    final Cursor skip(final Pattern pattern) throws CursorException {
        return skip(nextMatcher(pattern), () -> "expected %s".formatted(pattern));
    }

    private Cursor skip(final Matcher matcher, final Supplier<String> message) throws CursorException {
        if (matcher.lookingAt()) {
            index = matcher.end();
            return this;
        } else {
            throw new CursorException(message.get(), state(), matcher.hitEnd());
        }
    }

    private Matcher nextMatcher(final Pattern pattern) {
        return pattern.matcher(text).region(index, text.length());
    }

    @SuppressWarnings("MethodMayBeStatic")
    final <R> R to(final R result) {
        return result;
    }

    private record Position(int rowIndex, int colIndex) {}

    /**
     * Represents a snapshot of a cursor's state.
     */
    static final class State {

        private static final Pattern SUBTEXT = Pattern.compile(".{0,14}");
        private static final String MESSAGE = "%s%n" +
                                              "    found:  %s%n" +
                                              "    line:   %d%n" +
                                              "    column: %d%n" +
                                              "    note:   %s%n";

        private final String text;
        private final int index;
        private final Lazy<Position> position;

        private State(final String text, final int index) {
            this.text = text;
            this.index = index;
            this.position = Lazy.init(this::newPosition);
        }

        private Position newPosition() {
            final Matcher matcher = LINE_BREAK.matcher(text);
            int rowIndex = 0;
            int lastLineEnd = 0;
            while (matcher.find() && matcher.end() <= index) {
                rowIndex += 1;
                lastLineEnd = matcher.end();
            }
            return new Position(rowIndex, index - lastLineEnd);
        }

        @SuppressWarnings("MagicNumber")
        private String subtext() {
            final Matcher matcher = SUBTEXT.matcher(text)
                                           .region(index, text.length());
            if (matcher.lookingAt()) {
                final String result = matcher.group();
                return result.length() < 14 ? result + "[␃]" : result.substring(0, 13) + "[…]";
            } else {
                throw new IllegalStateException("should not happen");
            }
        }

        /**
         * The current row index of the current index position.
         */
        final int rowIndex() {
            return position.get().rowIndex;
        }

        /**
         * The current column index of the current index position.
         */
        final int colIndex() {
            return position.get().colIndex;
        }

        final String toMessage(final String head, final String note) {
            return MESSAGE.formatted(head, subtext(), rowIndex() + 1, colIndex() + 1, note);
        }
    }
}
