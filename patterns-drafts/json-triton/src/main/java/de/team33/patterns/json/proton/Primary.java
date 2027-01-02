package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

final class Primary implements Proton.Support {

    static final Proton.Support SUPPORT = new Primary();

    private static final Codec<Boolean, Json.Value> JSON_BOOLEAN =
            Codec.setup(Json::value, Json.Value::asBoolean);
    private static final Codec<BigDecimal, Json.Value> JSON_NUMBER =
            Codec.setup(Json::value, Json.Value::asBigDecimal);
    private static final Codec<String, Json.Value> JSON_STRING =
            Codec.setup(Json::value, Json.Value::asString);

    @SuppressWarnings("rawtypes")
    private static final Map<Class, Codec> CODECS = new HashMap<>();

    static {
        setup(Boolean.class, Codec.setup(Function.identity(), Function.identity()), JSON_BOOLEAN);
        setup(Byte.class, Codec.setup(BigDecimal::valueOf, BigDecimal::byteValueExact), JSON_NUMBER);
        setup(Short.class, Codec.setup(BigDecimal::valueOf, BigDecimal::shortValueExact), JSON_NUMBER);
        setup(Integer.class, Codec.setup(BigDecimal::valueOf, BigDecimal::intValueExact), JSON_NUMBER);
        setup(Long.class, Codec.setup(BigDecimal::valueOf, BigDecimal::longValueExact), JSON_NUMBER);
        setup(Float.class, Codec.setup(val -> new BigDecimal(val.toString()), BigDecimal::floatValue), JSON_NUMBER);
        setup(Double.class, Codec.setup(val -> new BigDecimal(val.toString()), BigDecimal::doubleValue), JSON_NUMBER);
        setup(BigInteger.class, Codec.setup(BigDecimal::new, BigDecimal::toBigIntegerExact), JSON_NUMBER);
        setup(BigDecimal.class, Codec.setup(Function.identity(), Function.identity()), JSON_NUMBER);
        setup(Character.class, Codec.setup(Object::toString, Primary::toChar), JSON_STRING);
        setup(String.class, Codec.setup(Function.identity(), Function.identity()), JSON_STRING);
    }

    private Primary() {}

    private static char toChar(final String s) {
        if (1 == s.length()) {
            return s.charAt(0);
        } else {
            throw new IllegalArgumentException("expected s to be a string of length 1 - but was \"%s\"".formatted(s));
        }
    }

    private static <M, S, F> void setup(final Class<M> mClass, final Codec<M, S> stage1, final Codec<S, F> stage2) {
        CODECS.put(mClass, Codec.staged(stage1, stage2));
    }

    @Override
    public final <T> Codec<T, Json.Value> codec(final Type<T> type) {
        return Util.cast(CODECS.get(type.core()));
    }
}
