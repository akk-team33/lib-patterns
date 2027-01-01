package de.team33.patterns.json.proton;

/**
 * Represents an encoder/decoder combo.
 *
 * @param <M> the model type
 * @param <F> the format type
 */
interface Codec<M, F> {

    F encode(final M model);

    M decode(final F format);
}
