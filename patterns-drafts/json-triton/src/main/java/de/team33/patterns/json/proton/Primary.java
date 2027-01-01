package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;
import java.util.function.Function;

final class Primary implements Mapping.Support {

    static final Mapping.Support SUPPORT = new Primary();

    private Primary() {}

    @Override
    public boolean supports(final Type<?> type) {
        return false;
    }

    @Override
    public <T> Function<T, Json.Value> encoder(final Type<T> type) {
        return null;
    }

    @Override
    public <T> Function<Json.Value, T> decoder(final Type<T> type) {
        return null;
    }

    private interface Key<T, S> extends Shelf.Key<Class<T>, Codec<T, S>> {

        Key<Boolean, Boolean> BOOLEAN = () -> Boolean.class;
        Key<Byte, BigDecimal> BYTE = () -> Byte.class;
        Key<Short, BigDecimal> SHORT = () -> Short.class;
        Key<Integer, BigDecimal> INTEGER = () -> Integer.class;
        Key<Long, BigDecimal> LONG = () -> Long.class;
        Key<Float, BigDecimal> FLOAT = () -> Float.class;
        Key<Double, BigDecimal> DOUBLE = () -> double.class;
        Key<BigInteger, BigDecimal> BIG_INTEGER = () -> BigInteger.class;
        Key<BigDecimal, BigDecimal> BIG_DECIMAL = () -> BigDecimal.class;
        Key<Character, String> CHARACTER = () -> Character.class;
        Key<String, String> STRING = () -> String.class;

        Set<Key> VALUES = Set.of(BOOLEAN, BYTE, SHORT, INTEGER, LONG, FLOAT, DOUBLE,
                                 BIG_INTEGER, BIG_DECIMAL, CHARACTER, STRING);
    }

    private record Staging<S>(Function<S, Json.Value> encoder, Function<Json.Value, S> decoder) {

    }

    private record Codec<T, S>(Function<T, S> encoding, Function<S, T> decoding) implements Mapping.Support {

        @Override
        public boolean supports(final Type<?> type) {
            return false;
        }

        @Override
        public <T> Function<T, Json.Value> encoder(final Type<T> type) {
            return null;
        }

        @Override
        public <T> Function<Json.Value, T> decoder(final Type<T> type) {
            return null;
        }
    }
}
