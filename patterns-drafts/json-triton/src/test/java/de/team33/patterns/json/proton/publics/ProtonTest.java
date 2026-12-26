package de.team33.patterns.json.proton.publics;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.json.proton.Proton;
import de.team33.patterns.typing.proteus.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProtonTest {

    static Stream<ToJsonCase<?>> toJsonCases() {
        return Stream.of(new ToJsonCase<>(boolean.class, true, Json.value(true)),
                         new ToJsonCase<>(Boolean.class, false, Json.value(false)),
                         new ToJsonCase<>(int.class, 1, Json.value(BigDecimal.valueOf(1))));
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
            return List.of(type, origin, expected).toString();
        }
    }
}