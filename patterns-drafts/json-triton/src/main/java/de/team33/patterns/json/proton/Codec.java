package de.team33.patterns.json.proton;

import java.util.function.Function;

/**
 * Represents an encoder/decoder combo.
 *
 * @param <M> the model type
 * @param <F> the format type
 */
interface Codec<M, F> {

    static <M, F> Codec<M, F> setup(final Function<? super M, ? extends F> encoder,
                                    final Function<? super F, ? extends M> decoder) {
        return new Codec<>() {

            @Override
            public F encode(final M model) {
                return encoder.apply(model);
            }

            @Override
            public M decode(final F format) {
                return decoder.apply(format);
            }
        };
    }

    F encode(final M model);

    M decode(final F format);
}
