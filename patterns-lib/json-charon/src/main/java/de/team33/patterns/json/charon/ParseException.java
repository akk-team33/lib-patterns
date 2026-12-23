package de.team33.patterns.json.charon;

import de.team33.patterns.cursor.alpha.Cursor;

/**
 * Defines an exception that may be thrown during a {@link Cursor} operation.
 */
final class ParseException extends java.lang.Exception {

    private final Cursor.State state;
    private final boolean hitEtx;

    private ParseException(final String message, final Cursor.State state, final boolean hitEtx) {
        super(state.toMessage(message, hitEtx ? "premature end of text" : "ordinary mismatch"));
        this.state = state;
        this.hitEtx = hitEtx;
    }

    ParseException(final String message, final Cursor cursor) {
        this(message, cursor.state(), cursor.hitBounds());
    }

    ParseException(final String message, final Cursor.State state, final ParseException cause) {
        this(message, state, cause.hitEtx);
        initCause(cause);
    }

    /**
     * Returns the {@link Cursor.State} of the {@link Cursor} in question
     * at the time <em>this</em> exception was thrown.
     */
    final Cursor.State state() {
        return state;
    }

    /**
     * Determines whether <em>this</em> exception was thrown because the end of the text
     * underlying the cursor in question was reached prematurely.
     */
    final boolean hitEtx() {
        return hitEtx;
    }
}
