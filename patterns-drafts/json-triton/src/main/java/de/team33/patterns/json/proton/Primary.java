package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static de.team33.patterns.json.proton.Codex.*;

final class Primary implements Proton.Support {

    static final Proton.Support SUPPORT = new Primary();

    @SuppressWarnings("rawtypes")
    private static final Map<Class, Codec> CODECS = new HashMap<>();

    static {
        setup(Boolean.class, Codec.combo(Function.identity(), Function.identity()), JSON_BOOLEAN);
        setup(Byte.class, Codec.combo(BigDecimal::valueOf, BigDecimal::byteValueExact), JSON_NUMBER);
        setup(Short.class, Codec.combo(BigDecimal::valueOf, BigDecimal::shortValueExact), JSON_NUMBER);
        setup(Integer.class, Codec.combo(BigDecimal::valueOf, BigDecimal::intValueExact), JSON_NUMBER);
        setup(Long.class, Codec.combo(BigDecimal::valueOf, BigDecimal::longValueExact), JSON_NUMBER);
        setup(Float.class, Codec.combo(val -> new BigDecimal(val.toString()), BigDecimal::floatValue), JSON_NUMBER);
        setup(Double.class, Codec.combo(val -> new BigDecimal(val.toString()), BigDecimal::doubleValue), JSON_NUMBER);
        setup(BigInteger.class, Codec.combo(BigDecimal::new, BigDecimal::toBigIntegerExact), JSON_NUMBER);
        setup(BigDecimal.class, Codec.combo(Function.identity(), Function.identity()), JSON_NUMBER);
        setup(Character.class, Codec.combo(Object::toString, Primary::toChar), JSON_STRING);
        setup(String.class, Codec.combo(Function.identity(), Function.identity()), JSON_STRING);
        setup(Class.class, Codec.combo(Class::getName, Primary::toClass), JSON_STRING);
    }

    private static Class<?> toClass(final String name) {
        try {
            return Class.forName(name);
        } catch (final ClassNotFoundException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    private Primary() {}

    private static char toChar(final String s) {
        if (1 == s.length()) {
            return s.charAt(0);
        } else {
            throw new IllegalArgumentException("expected a string of length 1 - but was \"%s\"".formatted(s));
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
