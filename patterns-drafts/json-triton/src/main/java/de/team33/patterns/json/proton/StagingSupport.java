package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.function.Function;

interface StagingSupport<S> extends Mapping.Support {

    <T> Function<T, S> preEncoder(Type<T> type);

    <T> Function<S, T> postDecoder(Type<T> type);

    Json.Value postEncode(S stage);

    S preDecode(Json.Value value);

    @Override
    default <T> Function<T, Json.Value> encoder(final Type<T> type) {
        final Function<T, S> preEncoder = preEncoder(type);
        return t -> postEncode(preEncoder.apply(t));
    }

    @Override
    default <T> Function<Json.Value, T> decoder(final Type<T> type) {
        final Function<S, T> postDecoder = postDecoder(type);
        return value -> postDecoder.apply(preDecode(value));
    }
}
