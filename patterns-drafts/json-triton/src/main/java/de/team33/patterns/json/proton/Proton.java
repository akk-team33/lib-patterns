package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

public class Proton {

    public static <T> Json.Value encode(final Class<T> type, final T origin) {
        return encode(Type.of(type), origin);
    }

    public static <T> Json.Value encode(final Type<T> type, final T origin) {
        return Mapping.encoder(type).apply(origin);
    }
}
