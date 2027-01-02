package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public final class Proton {

    @SuppressWarnings("rawtypes")
    private static final Map<Type, Codec> CODECS = new ConcurrentHashMap<>();

    private Proton() {}

    @SuppressWarnings("unchecked")
    private static <T> Codec<T, Json.Value> codec(final Type<T> type) {
        return CODECS.computeIfAbsent(type, Proton::newCodec);
    }

    private static <T> Codec<T, Json.Value> newCodec(final Type<T> type) {
        return Stream.of(Case.values())
                     .map(value -> value.codec(type))
                     .filter(Objects::nonNull)
                     .findFirst().orElseGet(() -> noCodec(type));
    }

    private static <T> Codec<T, Json.Value> noCodec(final Type<T> type) {
        return new Codec<>() {
            @Override
            public Json.Value encode(final T model) {
                throw new IllegalArgumentException("Cannot encode " + type + " to Json.Value");
            }

            @Override
            public T decode(final Json.Value format) {
                throw new IllegalArgumentException("Cannot decode Json.Value to " + type);
            }
        };
    }

    public static <T> Json.Value encode(final Class<T> type, final T origin) {
        return encode(Type.of(type), origin);
    }

    public static <T> Json.Value encode(final Type<T> type, final T origin) {
        return codec(type).encode(origin);
    }

    public static <T> T decode(final Class<T> type, final Json.Value value) {
        return decode(Type.of(type), Objects.requireNonNull(value, "a Json.Value must not be null"));
    }

    public static <T> T decode(final Type<T> type, final Json.Value value) {
        return codec(type).decode(value);
    }

    private enum Case implements Support {

        PRIMARY(Primary.SUPPORT),
        ENUMS(Enums.SUPPORT),
        ARRAYS(Arrays.SUPPORT);

        private final Support support;

        Case(final Support support) {
            this.support = support;
        }

        private static <T> Codec<T, Json.Value> proxy(final Type<T> type, final Codec<T, Json.Value> codec) {
            return type.core().isPrimitive() ? codec : nullable(codec);
        }

        private static <T> Codec<T, Json.Value> nullable(final Codec<T, Json.Value> codec) {
            return Codec.combo(model -> (null == model) ? Json.NULL : codec.encode(model),
                               json -> json.isNull() ? null : codec.decode(json));
        }

        @Override
        public <T> Codec<T, Json.Value> codec(final Type<T> type) {
            return Optional.ofNullable(support.codec(type.boxed()))
                           .map(codec -> proxy(type, codec))
                           .orElse(null);
        }
    }

    interface Support {

        <T> Codec<T, Json.Value> codec(final Type<T> type);
    }
}
