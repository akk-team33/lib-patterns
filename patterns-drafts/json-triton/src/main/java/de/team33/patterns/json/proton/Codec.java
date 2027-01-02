package de.team33.patterns.json.proton;

import java.util.function.Function;

/**
 * Represents an encoder/decoder combo.
 *
 * @param <M> the model type
 * @param <F> the format type
 */
interface Codec<M, F> {

    static <M, F> Codec<M, F> combo(final Function<? super M, ? extends F> encoder,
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

    static <M, S, F> Codec<M, F> staged(final Codec<M, S> stage1, final Codec<S, F> stage2) {
        return new Codec<>() {

            @Override
            public F encode(final M model) {
                return stage2.encode(stage1.encode(model));
            }

            @Override
            public M decode(final F format) {
                return stage1.decode(stage2.decode(format));
            }
        };
    }

    F encode(final M model);

    M decode(final F format);
}
