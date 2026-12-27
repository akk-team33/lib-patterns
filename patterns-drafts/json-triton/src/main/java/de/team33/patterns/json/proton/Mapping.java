package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Stream;

enum Mapping {

    BOOLEAN(Boolable.support()),
    NUMBER(Numerable.support()),
    ARRAY(Arrays.support());

    @SuppressWarnings("rawtypes")
    private static final Map<Type, Function> CACHE = new ConcurrentHashMap<>();

    private final Support support;

    Mapping(final Support support) {
        this.support = support;
    }

    @SuppressWarnings("unchecked")
    static <T> Function<T, Json.Value> encoder(final Type<T> type) {
        return CACHE.computeIfAbsent(type, Mapping::newJsonMapper);
    }

    private static <T> Function<T, Json.Value> newJsonMapper(final Type<T> type) {
        return Stream.of(values())
                     .filter(value -> value.support.supports(type))
                     .findFirst()
                     .map(value -> value.support.encoder(type))
                     .map(Mapping::nullable)
                     .orElseGet(() -> unsupported(type));
    }

    private static <T> Function<T, Json.Value> nullable(final Function<? super T, ? extends Json.Value> mapper) {
        return t -> (t == null) ? Json.NULL : mapper.apply(t);
    }

    private static <T> Function<T, Json.Value> unsupported(final Type<T> type) {
        return t -> {
            throw new IllegalArgumentException("Cannot map " + type + " to Json");
        };
    }

    interface Support {

        boolean supports(Type<?> type);

        <T> Function<T, Json.Value> encoder(Type<T> type);
    }
}
