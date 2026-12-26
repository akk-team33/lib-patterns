package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.function.Function;

public class Proton {

    public static <T> Json.Value toJson(final Class<T> type, final T origin) {
        return toJson(Type.of(type), origin);
    }

    public static <T> Json.Value toJson(final Type<T> type, final T origin) {
        final Function<T, Json.Value> mapper = Mapping.toJson(type);
        return mapper.apply(origin);
    }
}
