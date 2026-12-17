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
     * Returns the text underlying <em>this</em> cursor.
     */
    @SuppressWarnings("unused")
    final String text() {
        return text;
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
    @SuppressWarnings("WeakerAccess")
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
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    final boolean hasNext(final char token) {
        return hasNext() && (token == text.charAt(index));
    }

    /**
     * Returns the <em>next single character currently provided</em>* by <em>this</em> cursor
     * and sets <em>this</em> cursor's index immediately behind the found character.
     * <p>
     * *The <em>next single character currently provided</em> is the character at the cursor's current index.
     *
     * @throws Exception if the underlying text ends prematurely.
     */
    final char next() throws Exception {
        final char result = peek();
        skip();
        return result;
    }

    /**
     * Returns the <em>next fragment currently provided</em>* by <em>this</em> cursor
     * that matches the given <em>pattern</em> and sets <em>this</em> cursor's index
     * immediately behind the found fragment.
     * <p>
     * *The <em>next fragment currently provided</em> always begins at the cursor's current index.
     *
     * @throws Exception if the <em>next fragment currently provided</em> does not match the <em>pattern</em>
     *                   or the underlying text ends prematurely.
     */
    final String next(final Pattern pattern) throws Exception {
        final String result = peek(pattern);
        skipBy(result.length());
        return result;
    }

    /**
     * Returns the <em>next single character currently provided</em>* by <em>this</em> cursor. No side effects.
     * <p>
     * *The <em>next single character currently provided</em> is the character at the cursor's current index.
     *
     * @throws Exception if the underlying text ends prematurely.
     */
    final char peek() throws Exception {
        if (hasNext()) {
            return text.charAt(index);
        } else {
            throw new Exception("expected at least one more character", state(), true);
        }
    }

    /**
     * Returns the <em>next fragment currently provided</em>* by <em>this</em> cursor
     * that matches the given <em>pattern</em>. No side effects.
     * <p>
     * *The <em>next fragment currently provided</em> always begins at the cursor's current index.
     *
     * @throws Exception if the <em>next fragment currently provided</em> does not match the <em>pattern</em>
     *                   or the underlying text ends prematurely.
     */
    final String peek(final Pattern pattern) throws Exception {
        return peek(nextMatcher(pattern), () -> "expected %s".formatted(pattern));
    }

    private String peek(final Matcher matcher, final Supplier<String> message) throws Exception {
        if (matcher.lookingAt()) {
            return matcher.group();
        } else {
            throw new Exception(message.get(), state(), matcher.hitEnd());
        }
    }

    /**
     * Moves <em>this</em> cursor's index forward by one character.
     *
     * @return <em>this</em> cursor.
     * @throws Exception if the underlying text ends prematurely.
     */
    @SuppressWarnings({"WeakerAccess", "UnusedReturnValue"})
    final Cursor skip() throws Exception {
        return skipBy(1);
    }

    /**
     * Moves <em>this</em> cursor's index forward by <em>delta</em> characters.
     * A negative <em>delta</em> moves the index backward.
     *
     * @return <em>this</em> cursor.
     * @throws Exception if the underlying text ends (or starts) prematurely.
     */
    final Cursor skipBy(final int delta) throws Exception {
        return skipTo((long) index + delta, () -> "cannot skip by %d".formatted(delta));
    }

    @SuppressWarnings("ParameterHidesMemberVariable")
    private Cursor skipTo(final long index, final Supplier<String> message) throws Exception {
        if (0 <= index && index <= text.length()) {
            this.index = (int) index;
            return this;
        } else {
            throw new Exception(message.get(), state(), true);
        }
    }

    /**
     * Moves <em>this</em> cursor's index to the position immediately behind the <em>current text fragment</em>*,
     * which must match the given <em>token</em>.
     * <p>
     * *The <em>current text fragment</em> always begins at the cursor's current index.
     *
     * @return <em>this</em> cursor.
     * @throws Exception if the <em>current text fragment</em> does not match the <em>token</em>
     *                   or the underlying text ends prematurely.
     */
    final Cursor skip(final char token) throws Exception {
        final boolean hasNext = hasNext();
        if (hasNext && token == text.charAt(index)) {
            index += 1;
            return this;
        } else {
            throw new Exception("expected '%c'".formatted(token), state(), !hasNext);
        }
    }

    /**
     * Moves <em>this</em> cursor's index to the position immediately behind the <em>current text fragment</em>*,
     * which must match the given <em>pattern</em>.
     * <p>
     * *The <em>current text fragment</em> always begins at the cursor's current index.
     *
     * @return <em>this</em> cursor.
     * @throws Exception if the <em>current text fragment</em> does not match the <em>pattern</em>
     *                   or the underlying text ends prematurely.
     */
    @SuppressWarnings("UnusedReturnValue")
    final Cursor skip(final Pattern pattern) throws Exception {
        return skip(nextMatcher(pattern), () -> "expected %s".formatted(pattern));
    }

    private Cursor skip(final Matcher matcher, final Supplier<String> message) throws Exception {
        if (matcher.lookingAt()) {
            index = matcher.end();
            return this;
        } else {
            throw new Exception(message.get(), state(), matcher.hitEnd());
        }
    }

    private Matcher nextMatcher(final Pattern pattern) {
        return pattern.matcher(text).region(index, text.length());
    }

    private record Position(int rowIndex, int colIndex) {}

    /**
     * Defines an exception that may be thrown during a {@link Cursor} operation.
     */
    static final class Exception extends java.lang.Exception {

        private final Cursor.State state;
        private final boolean hitEtx;

        private Exception(final String message, final Cursor.State state, final boolean hitEtx) {
            super(state.toMessage(message, hitEtx ? "premature end of text" : "ordinary mismatch"));
            this.state = state;
            this.hitEtx = hitEtx;
        }

        Exception(final String message, final Cursor.State state, final Exception cause) {
            this(message, state, cause.hitEtx);
            initCause(cause);
        }

        /**
         * Returns the {@link Cursor.State} of the {@link Cursor} in question
         * at the time <em>this</em> exception was thrown.
         */
        @SuppressWarnings("unused")
        final Cursor.State state() {
            return state;
        }

        /**
         * Determines whether <em>this</em> exception was thrown because the end of the text
         * underlying the cursor in question was reached prematurely.
         */
        @SuppressWarnings("unused")
        final boolean hitEtx() {
            return hitEtx;
        }
    }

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
         * The underlying text.
         */
        @SuppressWarnings("unused")
        final String text() {
            return text;
        }

        /**
         * The current index position.
         */
        @SuppressWarnings("unused")
        final int index() {
            return index;
        }

        /**
         * The current row index of the current index position.
         */
        @SuppressWarnings("WeakerAccess")
        final int rowIndex() {
            return position.get().rowIndex;
        }

        /**
         * The current column index of the current index position.
         */
        @SuppressWarnings("WeakerAccess")
        final int colIndex() {
            return position.get().colIndex;
        }

        @SuppressWarnings("WeakerAccess")
        final String toMessage(final String head, final String tail) {
            return MESSAGE.formatted(head, subtext(), rowIndex() + 1, colIndex() + 1, tail);
        }
    }
}
