package de.team33.patterns.cursor.alpha;

import de.team33.patterns.lazy.janus.Lazy;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class does not provide a stable interface or implementation.
 * Do not refer from outside this module!
 */
public class Cursor {

    private static final Pattern LINE_BREAK = Pattern.compile("\\r\\n?|\\n");

    private final String text;
    private int index;
    private boolean hitBounds;

    public Cursor(final String text) {
        this(text, 0, false);
    }

    private Cursor(final String text, final int index, final boolean hitBounds) {
        this.text = Objects.requireNonNull(text);
        this.index = index;
        this.hitBounds = hitBounds;
    }

    /**
     * Returns <em>this</em> cursor's current index.
     */
    public final int index() {
        return index;
    }

    public final boolean hitBounds() {
        return hitBounds;
    }

    /**
     * Returns <em>this</em> cursor's current {@link State}.
     */
    public final State state() {
        return new State(text, index);
    }

    /**
     * Determines whether <em>this</em> cursor currently provides at least one next character.
     */
    public final boolean hasNext() {
        return matchBy(1).hasNext();
    }

    /**
     * Determines whether <em>this</em> cursor currently provides the given <em>token</em>.
     */
    public final boolean hasNext(final char token) {
        return matchOf(token).hasNext();
    }

    public final Optional<String> peek() {
        return Optional.ofNullable(matchBy(1).peek());
    }

    public final Optional<String> peek(final Pattern pattern) {
        return Optional.ofNullable(matchOf(pattern).peek());
    }

    /**
     * Moves <em>this</em> cursor's index forward by one character.
     *
     * @return {@code true} if the requested move has been possible and thus has actually been performed.
     */
    public final boolean skip() {
        return matchBy(1).skip();
    }

    /**
     * Moves <em>this</em> cursor's index forward by <em>delta</em> characters.
     * A negative <em>delta</em> moves the index backward.
     *
     * @return {@code true} if the requested move has been possible and thus has actually been performed.
     */
    public final boolean skipBy(final int delta) {
        return matchBy(delta).skip();
    }

    /**
     * Moves <em>this</em> cursor's index to the position immediately behind the <em>current text fragment</em>*,
     * which must match the given <em>token</em>.
     * <p>
     * *The <em>current text fragment</em> always begins at the cursor's current index.
     *
     * @return {@code true} if the requested move has been possible and thus has actually been performed.
     */
    public final boolean skip(final char token) {
        return matchOf(token).skip();
    }

    /**
     * Moves <em>this</em> cursor's index to the position immediately behind the <em>current text fragment</em>*,
     * which must match the given <em>pattern</em>.
     * <p>
     * *The <em>current text fragment</em> always begins at the cursor's current index.
     *
     * @return {@code true} if the requested move has been possible and thus has actually been performed.
     */
    public final boolean skip(final Pattern pattern) {
        return matchOf(pattern).skip();
    }

    public final Optional<String> next() {
        return Optional.ofNullable(matchBy(1).next());
    }

    public final Optional<String> next(final Pattern pattern) {
        return Optional.ofNullable(matchOf(pattern).next());
    }

    private Match matchBy(final int delta) {
        final long newIndex = (long) index + delta;
        if ((0 <= newIndex) && (newIndex <= text.length())) {
            return matchTo((int) newIndex);
        } else {
            return mismatch(true);
        }
    }

    private Match matchOf(final char token) {
        final boolean hit = index >= text.length();
        if (hit || text.charAt(index) != token) {
            return mismatch(hit);
        } else {
            return matchTo(index + 1);
        }
    }

    private Match matchOf(final Pattern pattern) {
        final Matcher matcher = pattern.matcher(text).region(index, text.length());
        if (matcher.lookingAt()) {
            return matchTo(matcher.end());
        } else {
            return mismatch(matcher.hitEnd());
        }
    }

    private Match matchTo(final int end) {
        return new Match(this, end);
    }

    private Match mismatch(final boolean hit) {
        return new Match(this, hit);
    }

    static final class Match {

        private final Cursor cursor;
        private final int start;
        private final int end;
        private final boolean hitBounds;

        private Match(final Cursor cursor, final int start, final int end, final boolean hitBounds) {
            this.cursor = cursor;
            this.start = start;
            this.end = end;
            this.hitBounds = hitBounds;
        }

        Match(final Cursor cursor, final int end) {
            this(cursor, cursor.index(), end, false);
        }

        Match(final Cursor cursor, final boolean hitBounds) {
            this(cursor, cursor.index(), ~cursor.index(), hitBounds);
        }

        final boolean hasNext() {
            cursor.hitBounds = hitBounds;
            return 0 <= end;
        }

        final boolean skip() {
            if (hasNext()) {
                cursor.index = end;
                return true;
            }
            return false;
        }

        @SuppressWarnings("ReturnOfNull")
        final String peek() {
            return hasNext() ? subText() : null;
        }

        @SuppressWarnings("ReturnOfNull")
        final String next() {
            return skip() ? subText() : null;
        }

        private String subText() {
            return cursor.text.substring(start, end);
        }
    }

    private record Position(int rowIndex, int colIndex) {}

    /**
     * Represents a snapshot of a cursor's state.
     */
    public static final class State {

        private static final Pattern SUBTEXT = Pattern.compile(".{0,14}", Pattern.DOTALL);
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

        public final String toMessage(final String head, final String note) {
            return MESSAGE.formatted(head, subtext(), rowIndex() + 1, colIndex() + 1, note);
        }
    }
}
