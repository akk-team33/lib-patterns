package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

class Prime implements Mapping.Support {

    static final Mapping.Support SUPPORT = new Prime();

    @SuppressWarnings("rawtypes")
    private final Map<Class, Codec> codecs = new HashMap<>();

    private Prime() {}

    private <T> Codec<T> codec(final Type<T> type) {
        return codecs.get()
    }

    @Override
    public boolean supports(final Type<?> type) {
        return false;
    }

    @Override
    public <T> Function<T, Json.Value> encoder(final Type<T> type) {
        return null;
    }

    @Override
    public <T> Function<Json.Value, T> decoder(final Type<T> type) {
        return null;
    }

    private record Codec<T>(Function<T, Json.Value> encoder, Function<Json.Value, T> decoder) {}

    private static class Codecs {

    }
}
