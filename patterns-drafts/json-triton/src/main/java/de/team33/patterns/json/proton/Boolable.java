package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.Set;
import java.util.function.Function;

final class Boolable {

    private static final Set<Class<?>> SUPPORTED = Set.of(boolean.class, Boolean.class);

    private Boolable() {}

    static Mapping.Support support() {
        return new Mapping.Support() {

            @Override
            public boolean supports(final Type<?> type) {
                return SUPPORTED.contains(type.core());
            }

            @Override
            public <T> Function<T, Json.Value> toJsonMapper(final Type<T> type) {
                return t -> Json.value((Boolean) t);
            }
        };
    }
}
