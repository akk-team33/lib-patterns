package de.team33.patterns.json.proton.publics;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.json.proton.Proton;
import de.team33.patterns.json.proton.testing.Supply;
import de.team33.patterns.typing.proteus.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProtonTest {

    private static final Supply SUPPLY = new Supply();

    static Stream<ToJsonCase<?>> toJsonCases() {
        return Stream.of(new ToJsonCase<>(boolean.class, true, Json.value(true)),
                         new ToJsonCase<>(Boolean.class, false, Json.value(false)),
                         nullToJsonCase(Boolean.class),
                         numberToJsonCase(byte.class, SUPPLY.anyByte()),
                         numberToJsonCase(Byte.class, SUPPLY.anyByte()),
                         nullToJsonCase(Byte.class),
                         numberToJsonCase(short.class, SUPPLY.anyShort()),
                         numberToJsonCase(Short.class, SUPPLY.anyShort()),
                         nullToJsonCase(Short.class),
                         numberToJsonCase(int.class, SUPPLY.anyInt()),
                         numberToJsonCase(Integer.class, SUPPLY.anyInt()),
                         nullToJsonCase(Integer.class),
                         numberToJsonCase(long.class, SUPPLY.anyLong()),
                         numberToJsonCase(Long.class, SUPPLY.anyLong()),
                         nullToJsonCase(Long.class),
                         numberToJsonCase(float.class, SUPPLY.anyFloat()),
                         numberToJsonCase(Float.class, SUPPLY.anyFloat()),
                         nullToJsonCase(Float.class),
                         numberToJsonCase(double.class, SUPPLY.anyDouble()),
                         numberToJsonCase(Double.class, SUPPLY.anyDouble()),
                         nullToJsonCase(Double.class),
                         numberToJsonCase(BigInteger.class, SUPPLY.anyBigInteger()),
                         nullToJsonCase(BigInteger.class),
                         numberToJsonCase(BigDecimal.class, SUPPLY.anyBigDecimal()),
                         nullToJsonCase(BigDecimal.class));
    }

    private static <T> ToJsonCase<T> nullToJsonCase(final Class<T> type) {
        return new ToJsonCase<>(type, null, Json.NULL);
    }

    private static <T> ToJsonCase<T> numberToJsonCase(final Class<T> type, final T value) {
        return new ToJsonCase<>(type, value, Json.value(new BigDecimal(value.toString())));
    }

    static Stream<ToJsonCase<?>> toJsonByClassCases() {
        return toJsonCases().filter(toJsonCase -> Objects.nonNull(toJsonCase.tClass));
    }

    @ParameterizedTest
    @MethodSource("toJsonByClassCases")
    final <T> void toJson_byClass(final ToJsonCase<T> given) {
        assertEquals(given.expected, Proton.toJson(given.tClass, given.origin));
    }

    @ParameterizedTest
    @MethodSource("toJsonCases")
    final <T> void toJson_byType(final ToJsonCase<T> given) {
        assertEquals(given.expected, Proton.toJson(given.type, given.origin));
    }

    record ToJsonCase<T>(Type<T> type, Class<T> tClass, T origin, Json.Value expected) {

        ToJsonCase(final Class<T> tClass, final T origin, final Json.Value expected) {
            this(Type.of(tClass), tClass, origin, expected);
        }

        ToJsonCase(final Type<T> type, final T origin, final Json.Value expected) {
            this(type, null, origin, expected);
        }

        @Override
        public String toString() {
            return Arrays.asList(type, origin, expected).toString();
        }
    }
}