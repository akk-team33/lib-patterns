package de.team33.patterns.json.proton;

import de.team33.patterns.typing.proteus.Type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.function.Function;
import java.util.stream.Stream;

enum Numbers {

    BYTE(Byte.class, BigDecimal::valueOf, BigDecimal::byteValueExact),
    SHORT(Short.class, BigDecimal::valueOf, BigDecimal::shortValueExact),
    INTEGER(Integer.class, BigDecimal::valueOf, BigDecimal::intValueExact),
    LONG(Long.class, BigDecimal::valueOf, BigDecimal::longValueExact),
    FLOAT(Float.class, flt -> new BigDecimal(flt.toString()), BigDecimal::floatValue),
    DOUBLE(Double.class, dbl -> new BigDecimal(dbl.toString()), BigDecimal::doubleValue),
    BIG_INTEGER(BigInteger.class, BigDecimal::new, BigDecimal::toBigIntegerExact),
    BIG_DECIMAL(BigDecimal.class, Function.identity(), Function.identity());

    @SuppressWarnings("AnonymousInnerClassWithTooManyMethods")
    static final Mapping.Support SUPPORT = new DecimalSupport() {

        @Override
        public boolean supports(final Type<?> type) {
            return stream().map(numbers -> numbers.type)
                           .anyMatch(c -> type.core().equals(c));
        }

        @Override
        public <T> Function<T, BigDecimal> preEncoder(final Type<T> type) {
            return stream().filter(numbers -> type.core().equals(numbers.type))
                           .findFirst()
                           .map(Numbers::<T>encoder)
                           .orElseThrow();
        }

        @Override
        public <T> Function<BigDecimal, T> postDecoder(final Type<T> type) {
            return stream().filter(numbers -> type.boxed().core().equals(numbers.type))
                           .findFirst()
                           .map(Numbers::<T>decoder)
                           .orElseThrow();
        }
    };

    private final Class<?> type;
    @SuppressWarnings("rawtypes")
    private final Function encoder;
    @SuppressWarnings("rawtypes")
    private final Function decoder;

    @SuppressWarnings("BoundedWildcard")
    <T> Numbers(final Class<T> type, final Function<T, BigDecimal> encoder, final Function<BigDecimal, T> decoder) {
        this.type = type;
        this.encoder = encoder;
        this.decoder = decoder;
    }

    private static Stream<Numbers> stream() {
        return Stream.of(values());
    }

    @SuppressWarnings("unchecked")
    private <T> Function<T, BigDecimal> encoder() {
        return encoder;
    }

    @SuppressWarnings("unchecked")
    private <T> Function<BigDecimal, T> decoder() {
        return decimal -> (T) decoder.apply(decimal);
    }
}
