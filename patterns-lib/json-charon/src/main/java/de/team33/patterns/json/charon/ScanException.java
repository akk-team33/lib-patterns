package de.team33.patterns.json.charon;

/**
 * Defines an exception that may be thrown during a {@link Cursor} operation.
 */
final class ScanException extends java.lang.Exception {

    private final Cursor.State state;
    private final boolean hitEtx;

    ScanException(final String message, final Cursor.State state, final boolean hitEtx) {
        super(state.toMessage(message, hitEtx ? "premature end of text" : "ordinary mismatch"));
        this.state = state;
        this.hitEtx = hitEtx;
    }

    ScanException(final String message, final Cursor.State state, final ScanException cause) {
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
