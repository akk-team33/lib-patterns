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
    private static final Map<Type, Function> ENCODERS = new ConcurrentHashMap<>();
    @SuppressWarnings("rawtypes")
    private static final Map<Type, Function> DECODERS = new ConcurrentHashMap<>();

    private final Support support;

    Mapping(final Support support) {
        this.support = support;
    }

    @SuppressWarnings("unchecked")
    static <T> Function<T, Json.Value> encoder(final Type<T> type) {
        return ENCODERS.computeIfAbsent(type, Mapping::newEncoder);
    }

    @SuppressWarnings("unchecked")
    static <T> Function<Json.Value, T> decoder(final Type<T> type) {
        return DECODERS.computeIfAbsent(type, Mapping::newDecoder);
    }

    private static <T> Function<T, Json.Value> newEncoder(final Type<T> type) {
        return Stream.of(values())
                     .filter(value -> value.support.supports(type))
                     .findFirst()
                     .map(value -> value.support.encoder(type))
                     .map(Mapping::nullEncodable)
                     .orElseGet(() -> noEncoder(type));
    }

    private static <T> Function<Json.Value, T> newDecoder(final Type<T> type) {
        return Stream.of(values())
                     .filter(value -> value.support.supports(type))
                     .findFirst()
                     .map(value -> value.support.decoder(type))
                     .map(Mapping::nullDecodable)
                     .orElseGet(() -> noDecoder(type));
    }

    private static <T> Function<T, Json.Value> nullEncodable(final Function<? super T, ? extends Json.Value> mapper) {
        return t -> (t == null) ? Json.NULL : mapper.apply(t);
    }

    @SuppressWarnings("ReturnOfNull")
    private static <T> Function<Json.Value, T> nullDecodable(final Function<? super Json.Value, ? extends T> mapper) {
        return value -> value.isNull() ? null : mapper.apply(value);
    }

    private static <T> Function<T, Json.Value> noEncoder(final Type<T> type) {
        return t -> {
            throw new IllegalArgumentException("Cannot map " + type + " to Json");
        };
    }

    private static <T> Function<Json.Value, T> noDecoder(final Type<T> type) {
        return t -> {
            throw new IllegalArgumentException("Cannot map Json to " + type);
        };
    }

    interface Support {

        boolean supports(Type<?> type);

        <T> Function<T, Json.Value> encoder(Type<T> type);

        <T> Function<Json.Value, T> decoder(Type<T> type);
    }
}
