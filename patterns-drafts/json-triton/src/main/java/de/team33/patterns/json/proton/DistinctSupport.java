package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.function.Function;

class DistinctSupport<X, S> implements Mapping.Support {

    private final Class<X> tClass;
    private final Function<X, S> preEncoder;
    private final Function<S, Json.Value> postEncoder;
    private final Function<Json.Value, S> preDecoder;
    private final Function<S, X> postDecoder;

    DistinctSupport(final Class<X> tClass,
                    final Function<X, S> preEncoder, final Function<S, Json.Value> postEncoder,
                    final Function<Json.Value, S> preDecoder, final Function<S, X> postDecoder) {
        this.tClass = tClass;
        this.preEncoder = preEncoder;
        this.postEncoder = postEncoder;
        this.preDecoder = preDecoder;
        this.postDecoder = postDecoder;
    }

    private X cast(final Object o) {
        return tClass.cast(o);
    }

    @Override
    public boolean supports(final Type<?> type) {
        return tClass.equals(type.core());
    }

    @Override
    public <U> Function<U, Json.Value> encoder(final Type<U> type) {
        return u -> postEncoder.apply(preEncoder.apply(tClass.cast(u)));
    }

    @SuppressWarnings("unchecked")
    @Override
    public <U> Function<Json.Value, U> decoder(final Type<U> type) {
        return value -> (U) postDecoder.apply(preDecoder.apply(value));
    }
}
