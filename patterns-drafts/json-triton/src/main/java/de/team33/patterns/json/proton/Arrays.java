package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.lang.reflect.Array;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

final class Arrays {

    @SuppressWarnings("AnonymousInnerClassWithTooManyMethods")
    static final Mapping.Support SUPPORT = new Mapping.Support() {

        @Override
        public boolean supports(final Type<?> type) {
            return type.core().isArray();
        }

        @Override
        public <T> Function<T, Json.Value> encoder(final Type<T> type) {
            return t -> encode(type, t);
        }

        @SuppressWarnings("BoundedWildcard")
        @Override
        public <T> Function<Json.Value, T> decoder(final Type<T> type) {
            return t -> decode(type, t);
        }
    };

    private Arrays() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> T decode(final Type<T> type, final Json.Value value) {
        assert type.core().isArray();
        assert value.isArray();
        // - - - - - - - - - - - - - - - -
        final Type subType = type.actualParameters().get(0);
        final List<Json.Value> list = value.asList();
        final Object array = Array.newInstance(subType.core(), list.size());
        for (int index = 0; index < list.size(); ++index) {
            final Json.Value e = list.get(index);
            final Object decode = Proton.decode(subType, e);
            Array.set(array, index, decode);
        }
        return (T) array;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Json.Value encode(final Type<?> type, final Object array) {
        final Type subType = type.actualParameters().get(0);
        return IntStream.range(0, java.lang.reflect.Array.getLength(array))
                        .mapToObj(index -> java.lang.reflect.Array.get(array, index))
                        .map(element -> Proton.encode(subType, element))
                        .collect(Json.arrayCollector());
    }
}
