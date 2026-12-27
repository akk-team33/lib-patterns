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

    public static <T> T decode(final Class<T> type, final Json.Value value) {
        return decode(Type.of(type), value);
    }

    public static <T> T decode(final Type<T> type, final Json.Value value) {
        return Mapping.decoder(type).apply(value);
    }
}
