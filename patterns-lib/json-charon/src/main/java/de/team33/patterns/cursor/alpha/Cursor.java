package de.team33.patterns.cursor.alpha;

import de.team33.patterns.lazy.janus.Lazy;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class does not provide a stable interface or implementation.
 * Do not refer from outside this module!
 */
@SuppressWarnings("ReturnOfInnerClass")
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

    /**
     * Determines whether the last query on <em>this</em> cursor hit a boundary of the underlying text
     * without the query being able to complete successfully.
     */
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
     * Returns a {@link Match} that determines the presence of a single next character.
     */
    public final Match next() {
        return next(1);
    }

    /**
     * Returns a {@link Match} that determines the presence of <em>delta</em> next characters.
     * <p>
     * if <em>delta</em> is negative it effectively determines previous characters.
     */
    @SuppressWarnings("OverloadedMethodsWithSameNumberOfParameters")
    public final Match next(final int delta) {
        final long newIndex = (long) index + delta;
        if ((0 <= newIndex) && (newIndex <= text.length())) {
            return new MyMatch((int) newIndex);
        } else {
            return new MyMatch(true);
        }
    }

    /**
     * Returns a {@link Match} that determines the presence of a single next character
     * that equals the given <em>token</em>.
     */
    @SuppressWarnings("OverloadedMethodsWithSameNumberOfParameters")
    public final Match next(final char token) {
        final boolean hit = index >= text.length();
        if (hit || text.charAt(index) != token) {
            return new MyMatch(hit);
        } else {
            return new MyMatch(index + 1);
        }
    }

    /**
     * Returns a {@link Match} that determines the presence of a next character sequence
     * that matches the given <em>pattern</em>.
     */
    public final Match next(final Pattern pattern) {
        final Matcher matcher = pattern.matcher(text).region(index, text.length());
        if (matcher.lookingAt()) {
            return new MyMatch(matcher.end());
        } else {
            return new MyMatch(matcher.hitEnd());
        }
    }

    private final class MyMatch extends Match {

        @SuppressWarnings("InnerClassFieldHidesOuterClassField")
        private final boolean hitBounds;

        private MyMatch(final int end) {
            super(index, end);
            this.hitBounds = false;
        }

        private MyMatch(final boolean hitBounds) {
            super(index, ~index);
            this.hitBounds = hitBounds;
        }

        @Override
        final String text() {
            return Cursor.this.text;
        }

        public final boolean isReal() {
            Cursor.this.hitBounds = hitBounds;
            return end() >= 0;
        }

        public final boolean skip() {
            if (isReal()) {
                Cursor.this.index = end();
                return true;
            }
            return false;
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
