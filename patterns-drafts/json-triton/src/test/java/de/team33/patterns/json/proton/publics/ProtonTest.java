package de.team33.patterns.json.proton.publics;

import de.team33.patterns.arbitrary.mimas.Generator;
import de.team33.patterns.json.charon.Json;
import de.team33.patterns.json.proton.Proton;
import de.team33.patterns.json.proton.sample.EnumSample;
import de.team33.patterns.json.proton.testing.Supply;
import de.team33.patterns.typing.proteus.Type;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProtonTest {

    private static final Supply SUPPLY = new Supply();

    static Stream<DecodeCase<?>> failNullCases() {
        return Stream.of(nullCase(void.class),
                         nullCase(boolean.class),
                         nullCase(byte.class),
                         nullCase(short.class),
                         nullCase(int.class),
                         nullCase(long.class),
                         nullCase(float.class),
                         nullCase(double.class),
                         nullCase(char.class))
                     .map(DecodeCase::new);
    }

    static Stream<EncodeCase<?>> encodeCases() {
        final int[] ints = {SUPPLY.anyInt(), SUPPLY.anyInt(), SUPPLY.anyInt(), SUPPLY.anyInt()};
        final BigInteger[] bigIntegers = SUPPLY.stream(Generator::anyBigInteger).limit(8).toArray(BigInteger[]::new);
        return Stream.of(new EncodeCase<>(boolean.class, true, Json.value(true)),
                         new EncodeCase<>(Boolean.class, false, Json.value(false)),
                         nullCase(Boolean.class),
                         numberCase(byte.class, SUPPLY.anyByte()),
                         numberCase(Byte.class, SUPPLY.anyByte()),
                         nullCase(Byte.class),
                         numberCase(short.class, SUPPLY.anyShort()),
                         numberCase(Short.class, SUPPLY.anyShort()),
                         nullCase(Short.class),
                         numberCase(int.class, SUPPLY.anyInt()),
                         numberCase(Integer.class, SUPPLY.anyInt()),
                         nullCase(Integer.class),
                         numberCase(long.class, SUPPLY.anyLong()),
                         numberCase(Long.class, SUPPLY.anyLong()),
                         nullCase(Long.class),
                         numberCase(float.class, SUPPLY.anyFloat()),
                         numberCase(Float.class, SUPPLY.anyFloat()),
                         nullCase(Float.class),
                         numberCase(double.class, SUPPLY.anyDouble()),
                         numberCase(Double.class, SUPPLY.anyDouble()),
                         nullCase(Double.class),
                         numberCase(BigInteger.class, SUPPLY.anyBigInteger()),
                         nullCase(BigInteger.class),
                         numberCase(BigDecimal.class, SUPPLY.anyBigDecimal()),
                         nullCase(BigDecimal.class),
                         stringCase(String.class, SUPPLY.anyString()),
                         stringCase(char.class, SUPPLY.anyChar()),
                         stringCase(Character.class, SUPPLY.anyChar()),
                         stringCase(EnumSample.class, SUPPLY.anyOf(EnumSample.class)),
                         new EncodeCase<>(Class.class, EnumSample.class, Json.value(EnumSample.class.getName())),
                         stringCase(Instant.class, SUPPLY.anyInstant()),
                         stringCase(UUID.class, UUID.randomUUID()),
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

    private static <T> EncodeCase<T> nullCase(final Class<T> type) {
        return new EncodeCase<>(type, null, Json.NULL);
    }

    @SuppressWarnings("BoundedWildcard")
    private static <T> EncodeCase<T> numberCase(final Class<T> type, final T value) {
        return new EncodeCase<>(type, value, Json.value(new BigDecimal(value.toString())));
    }

    @SuppressWarnings("BoundedWildcard")
    private static <T> EncodeCase<T> stringCase(final Class<T> type, final T value) {
        return new EncodeCase<>(type, value, Json.value(value.toString()));
    }

    static Stream<EncodeCase<?>> encodeByClassCases() {
        return encodeCases().filter(encodeCase -> Objects.nonNull(encodeCase.tClass));
    }

    static Stream<DecodeCase<?>> decodeCases() {
        return encodeCases().map(DecodeCase::new);
    }

    private static List<Object> asList(final Object array) {
        final List<Object> result = new ArrayList<>(Array.getLength(array));
        for (int i = 0; i < Array.getLength(array); ++i) {
            result.add(Array.get(array, i));
        }
        return result;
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

    @Test
    final void decode_null() {
        assertThrows(NullPointerException.class,
                     () -> Proton.decode(String.class, null)); //.printStackTrace();
    }

    @ParameterizedTest
    @MethodSource("failNullCases")
    final <T> void decode_JsonNull_primitive(final DecodeCase<T> given) {
        assertThrows(IllegalArgumentException.class,
                     () -> Proton.decode(given.tClass, given.origin)).printStackTrace();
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