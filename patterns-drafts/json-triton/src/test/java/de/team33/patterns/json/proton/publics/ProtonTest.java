package de.team33.patterns.json.proton.publics;

import de.team33.patterns.arbitrary.mimas.Generator;
import de.team33.patterns.json.charon.Json;
import de.team33.patterns.json.proton.Proton;
import de.team33.patterns.json.proton.testing.Supply;
import de.team33.patterns.typing.proteus.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProtonTest {

    private static final Supply SUPPLY = new Supply();

    static Stream<EncodeCase<?>> encodeCases() {
        final int[] ints = {SUPPLY.anyInt(), SUPPLY.anyInt(), SUPPLY.anyInt(), SUPPLY.anyInt()};
        final BigInteger[] bigIntegers = SUPPLY.stream(Generator::anyBigInteger).limit(8).toArray(BigInteger[]::new);
        return Stream.of(new EncodeCase<>(boolean.class, true, Json.value(true)),
                         new EncodeCase<>(Boolean.class, false, Json.value(false)),
                         nullEncodeCase(boolean.class),
                         nullEncodeCase(Boolean.class),
                         numberEncodeCase(byte.class, SUPPLY.anyByte()),
                         numberEncodeCase(Byte.class, SUPPLY.anyByte()),
                         nullEncodeCase(Byte.class),
                         numberEncodeCase(short.class, SUPPLY.anyShort()),
                         numberEncodeCase(Short.class, SUPPLY.anyShort()),
                         nullEncodeCase(Short.class),
                         numberEncodeCase(int.class, SUPPLY.anyInt()),
                         numberEncodeCase(Integer.class, SUPPLY.anyInt()),
                         nullEncodeCase(Integer.class),
                         numberEncodeCase(long.class, SUPPLY.anyLong()),
                         numberEncodeCase(Long.class, SUPPLY.anyLong()),
                         nullEncodeCase(Long.class),
                         numberEncodeCase(float.class, SUPPLY.anyFloat()),
                         numberEncodeCase(Float.class, SUPPLY.anyFloat()),
                         nullEncodeCase(Float.class),
                         numberEncodeCase(double.class, SUPPLY.anyDouble()),
                         numberEncodeCase(Double.class, SUPPLY.anyDouble()),
                         nullEncodeCase(Double.class),
                         numberEncodeCase(BigInteger.class, SUPPLY.anyBigInteger()),
                         nullEncodeCase(BigInteger.class),
                         numberEncodeCase(BigDecimal.class, SUPPLY.anyBigDecimal()),
                         nullEncodeCase(BigDecimal.class),
                         new EncodeCase<>(int[].class, ints, encode(ints)),
                         new EncodeCase<>(BigInteger[].class, bigIntegers, encode(bigIntegers)));
    }

    private static Json.Value encode(final BigInteger[] bigArray) {
        return Stream.of(bigArray)
                     .map(BigDecimal::new)
                     .map(Json::value)
                     .collect(Json.arrayCollector());
    }

    private static Json.Value encode(final int[] intArray) {
        return IntStream.of(intArray)
                        .mapToObj(BigDecimal::valueOf)
                        .map(Json::value)
                        .collect(Json.arrayCollector());
    }

    private static <T> EncodeCase<T> nullEncodeCase(final Class<T> type) {
        return new EncodeCase<>(type, null, Json.NULL);
    }

    @SuppressWarnings("BoundedWildcard")
    private static <T> EncodeCase<T> numberEncodeCase(final Class<T> type, final T value) {
        return new EncodeCase<>(type, value, Json.value(new BigDecimal(value.toString())));
    }

    static Stream<EncodeCase<?>> encodeByClassCases() {
        return encodeCases().filter(encodeCase -> Objects.nonNull(encodeCase.tClass));
    }

    static Stream<DecodeCase<?>> decodeCases() {
        return encodeCases().map(DecodeCase::new);
    }

    static Stream<DecodeCase<?>> decodeByClassCases() {
        return encodeByClassCases().map(DecodeCase::new);
    }

    @ParameterizedTest
    @MethodSource("encodeByClassCases")
    final <T> void encode_byClass(final EncodeCase<T> given) {
        assertEquals(given.expected, Proton.encode(given.tClass, given.origin));
    }

    @ParameterizedTest
    @MethodSource("encodeCases")
    final <T> void encode_byType(final EncodeCase<T> given) {
        assertEquals(given.expected, Proton.encode(given.type, given.origin));
    }

    @ParameterizedTest
    @MethodSource("decodeCases")
    final <T> void decode_byClass(final DecodeCase<T> given) {
        final T result = Proton.decode(given.tClass, given.origin);
        if (given.tClass.isArray()) {
            assertEquals(asList(given.expected), asList(result));
        } else {
            assertEquals(given.expected, result);
        }
    }

    @ParameterizedTest
    @MethodSource("decodeCases")
    final <T> void decode_byType(final DecodeCase<T> given) {
        final T result = Proton.decode(given.type, given.origin);
        if (given.type.core().isArray()) {
            assertEquals(asList(given.expected), asList(result));
        } else {
            assertEquals(given.expected, result);
        }
    }

    private List<Object> asList(final Object array) {
        final List<Object> result = new ArrayList<>(Array.getLength(array));
        for (int i = 0; i < Array.getLength(array); ++i) {
            result.add(Array.get(array, i));
        }
        return result;
    }

    record DecodeCase<T>(Type<T> type, Class<T> tClass, Json.Value origin, T expected) {

        DecodeCase(final EncodeCase<T> ec) {
            this(ec.type, ec.tClass, ec.expected, ec.origin);
        }

        @Override
        public String toString() {
            return Arrays.asList(type, origin, expected).toString();
        }
    }

    record EncodeCase<T>(Type<T> type, Class<T> tClass, T origin, Json.Value expected) {

        EncodeCase(final Class<T> tClass, final T origin, final Json.Value expected) {
            this(Type.of(tClass), tClass, origin, expected);
        }

        EncodeCase(final Type<T> type, final T origin, final Json.Value expected) {
            this(type, null, origin, expected);
        }

        @Override
        public String toString() {
            return Arrays.asList(type, origin, expected).toString();
        }
    }
}