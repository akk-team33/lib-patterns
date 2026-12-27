package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.function.Function;
import java.util.stream.Stream;

enum Numerable {

    BYTE(Byte.class, BigDecimal::valueOf),
    SHORT(Short.class, BigDecimal::valueOf),
    INTEGER(Integer.class, BigDecimal::valueOf),
    LONG(Long.class, BigDecimal::valueOf),
    FLOAT(Float.class, flt -> new BigDecimal(flt.toString())),
    DOUBLE(Double.class, dbl -> new BigDecimal(dbl.toString())),
    BIG_INTEGER(BigInteger.class, BigDecimal::new),
    BIG_DECIMAL(BigDecimal.class, Function.identity());

    private static final Mapping.Support SUPPORT = new Mapping.Support() {

        @Override
        public boolean supports(final Type<?> type) {
            return stream().map(numerable -> numerable.type)
                           .anyMatch(c -> type.boxed().core().equals(c));
        }

        @Override
        public <T> Function<T, Json.Value> toJsonMapper(final Type<T> type) {
            return stream().filter(numerable -> type.boxed().core().equals(numerable.type))
                           .findFirst()
                           .map(Numerable::<T>toJsonMapper)
                           .orElseThrow();
        }
    };
    private final Class<?> type;
    private final Function<Object, BigDecimal> toBigDecimal;
    @SuppressWarnings("unchecked")
    <T> Numerable(final Class<T> type, final Function<T, BigDecimal> toBigDecimal) {
        this.type = type;
        this.toBigDecimal = (Function<Object, BigDecimal>) toBigDecimal;
    }

    private static Stream<Numerable> stream() {
        return Stream.of(values());
    }

    static Mapping.Support support() {
        return SUPPORT;
    }

    private <T> Function<T, Json.Value> toJsonMapper() {
        return t -> Json.value(toBigDecimal.apply(t));
    }
}
