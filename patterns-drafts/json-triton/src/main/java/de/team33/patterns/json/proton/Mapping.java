package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Stream;

enum Mapping {

    PRIME(Prime.SUPPORT),
    ARRAY(Arrays.SUPPORT),
    ENUM(Enums.SUPPORT),
    BOOLEAN(Boolable.SUPPORT),
    NUMBER(Numerable.SUPPORT),
    STRING(Stringable.SUPPORT);

    @SuppressWarnings("rawtypes")
    private static final Map<Type, Function> ENCODERS = new ConcurrentHashMap<>();
    @SuppressWarnings("rawtypes")
    private static final Map<Type, Function> DECODERS = new ConcurrentHashMap<>();

    private final Support support;

    Mapping(final Support support) {
        this.support = new Supplement(support);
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
                     .orElseGet(() -> noEncoder(type));
    }

    private static <T> Function<Json.Value, T> newDecoder(final Type<T> type) {
        return Stream.of(values())
                     .filter(value -> value.support.supports(type))
                     .findFirst()
                     .map(value -> value.support.decoder(type))
                     .orElseGet(() -> noDecoder(type));
    }

    private static <T> Function<T, Json.Value> noEncoder(final Type<T> type) {
        return t -> {
            throw new IllegalArgumentException("Cannot map " + type + " to any Json.Value");
        };
    }

    private static <T> Function<Json.Value, T> noDecoder(final Type<T> type) {
        return t -> {
            throw new IllegalArgumentException("Cannot map any Json.Value to " + type);
        };
    }

    interface Support {

        boolean supports(Type<?> type);

        <T> Function<T, Json.Value> encoder(Type<T> type);

        <T> Function<Json.Value, T> decoder(Type<T> type);
    }

    @SuppressWarnings("BoundedWildcard")
    private record Supplement(Support core) implements Support {

        private static <T> Function<T, Json.Value> respectNull(final Function<T, Json.Value> encoder) {
            return t -> (null == t) ? Json.NULL : encoder.apply(t);
        }

        @SuppressWarnings("ReturnOfNull")
        private static <T> Function<Json.Value, T> acceptNull(final Function<Json.Value, T> decoder) {
            return value -> value.isNull() ? null : decoder.apply(value);
        }

        private static <T> T refuseNull(final Type<T> type) {
            throw new IllegalArgumentException("Cannot map Json.NULL to (primitive) " + type);
        }

        private static <T> Function<Json.Value, T> rejectNull(final Type<T> type,
                                                              final Function<Json.Value, T> decoder) {
            return value -> value.isNull() ? refuseNull(type) : decoder.apply(value);
        }

        private static <T> Function<Json.Value, T> confineNull(final Type<T> type,
                                                               final Function<Json.Value, T> decoder) {
            return type.core().isPrimitive() ? rejectNull(type, decoder) : acceptNull(decoder);
        }

        @Override
        public boolean supports(final Type<?> type) {
            return core.supports(type.boxed());
        }

        @Override
        public <T> Function<T, Json.Value> encoder(final Type<T> type) {
            return respectNull(core.encoder(type.boxed()));
        }

        @Override
        public <T> Function<Json.Value, T> decoder(final Type<T> type) {
            return confineNull(type, core.decoder(type.boxed()));
        }
    }
}
