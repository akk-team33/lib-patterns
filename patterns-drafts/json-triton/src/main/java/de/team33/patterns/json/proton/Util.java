package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;

final class Util {

    private Util() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    static <T> Codec<T, Json.Value> cast(final Codec codec) {
        return codec;
    }
}
