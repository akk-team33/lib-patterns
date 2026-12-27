package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.function.Function;
import java.util.stream.Stream;

enum Numerable {

    BYTE(Byte.class, BigDecimal::valueOf, BigDecimal::byteValueExact),
    SHORT(Short.class, BigDecimal::valueOf, BigDecimal::shortValueExact),
    INTEGER(Integer.class, BigDecimal::valueOf, BigDecimal::intValueExact),
    LONG(Long.class, BigDecimal::valueOf, BigDecimal::longValueExact),
    FLOAT(Float.class, flt -> new BigDecimal(flt.toString()), BigDecimal::floatValue),
    DOUBLE(Double.class, dbl -> new BigDecimal(dbl.toString()), BigDecimal::doubleValue),
    BIG_INTEGER(BigInteger.class, BigDecimal::new, BigDecimal::toBigIntegerExact),
    BIG_DECIMAL(BigDecimal.class, Function.identity(), Function.identity());

    @SuppressWarnings("AnonymousInnerClassWithTooManyMethods")
    private static final Mapping.Support SUPPORT = new Mapping.Support() {

        @Override
        public boolean supports(final Type<?> type) {
            return stream().map(numerable -> numerable.type)
                           .anyMatch(c -> type.boxed().core().equals(c));
        }

        @Override
        public <T> Function<T, Json.Value> encoder(final Type<T> type) {
            return stream().filter(numerable -> type.boxed().core().equals(numerable.type))
                           .findFirst()
                           .map(Numerable::<T>encoder)
                           .orElseThrow();
        }

        @Override
        public <T> Function<Json.Value, T> decoder(final Type<T> type) {
            return stream().filter(numerable -> type.boxed().core().equals(numerable.type))
                           .findFirst()
                           .map(Numerable::<T>decoder)
                           .orElseThrow();
        }
    };

    private final Class<?> type;
    private final Function<Object, BigDecimal> encoder;
    private final Function<? super BigDecimal, ?> decoder;

    @SuppressWarnings("unchecked")
    <T> Numerable(final Class<T> type,
                  final Function<T, BigDecimal> encoder,
                  final Function<? super BigDecimal, T> decoder) {
        this.type = type;
        this.encoder = (Function<Object, BigDecimal>) encoder;
        this.decoder = decoder;
    }

    private static Stream<Numerable> stream() {
        return Stream.of(values());
    }

    static Mapping.Support support() {
        return SUPPORT;
    }

    private <T> Function<T, Json.Value> encoder() {
        return t -> Json.value(encoder.apply(t));
    }

    @SuppressWarnings("unchecked")
    private <T> Function<Json.Value, T> decoder() {
        return value -> (T) decoder.apply(value.asBigDecimal());
    }
}
