package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.function.Function;

final class Enums implements Mapping.Support {

    static final Mapping.Support SUPPORT = new Enums();

    private Enums() {}

    private static String encode(final Enum<?> e) {
        return e.name();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <E> E decode(final Class enumClass, final String name) {
        return (E) Enum.valueOf(enumClass, name);
    }

    @Override
    public boolean supports(final Type<?> type) {
        return Enum.class.isAssignableFrom(type.core());
    }

    @Override
    public <T> Function<T, Json.Value> encoder(final Type<T> type) {
        return e -> Json.value(encode((Enum<?>) e));
    }

    @Override
    public <T> Function<Json.Value, T> decoder(final Type<T> type) {
        return value -> decode(type.core(), value.asString());
    }
}
