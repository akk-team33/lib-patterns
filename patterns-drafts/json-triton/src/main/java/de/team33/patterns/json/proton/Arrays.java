package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.function.Function;
import java.util.stream.IntStream;

final class Arrays {

    private static final Mapping.Support SUPPORT = new Mapping.Support() {

        @Override
        public boolean supports(final Type<?> type) {
            return type.core().isArray();
        }

        @Override
        public <T> Function<T, Json.Value> encoder(final Type<T> type) {
            return t -> encode(type, t);
        }
    };

    private Arrays() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Json.Value encode(final Type<?> type, final Object array) {
        final Type subType = type.actualParameters().get(0);
        return IntStream.range(0, java.lang.reflect.Array.getLength(array))
                        .mapToObj(index -> java.lang.reflect.Array.get(array, index))
                        .map(element -> Proton.encode(subType, element))
                        .collect(Json.arrayCollector());
    }

    static Mapping.Support support() {
        return SUPPORT;
    }
}
