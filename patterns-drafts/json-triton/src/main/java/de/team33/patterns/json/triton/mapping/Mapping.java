package de.team33.patterns.json.triton.mapping;

import de.team33.patterns.collection.mneme.FinalMap;
import de.team33.patterns.json.charon.Json;
import de.team33.patterns.records.metis.Metis;
import de.team33.patterns.typing.proteus.Type;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class Mapping<S> {

    private static final List<Mapping<?>> VALUES = List.of(
            new Boolable(),
            new Numerable(),
            new Mappable(),
            new Listable(),
            new Stringable());
    private static final Mapper MISSING = new Mapper(null, null, null);
    private final Map<Type, Mapper> mappers = new ConcurrentHashMap<>();

    public static <T> Json.Value encode(final Type<T> type, final T value) {
        final Mapping<?> mapping = mapping(type);
        final Mapper<T, ?> mapper = mapping.mapper(type);
        return mapper.encode(value);
    }

    private static <T> Mapping<?> mapping(final Type<T> type) {
        return VALUES.stream()
                     .filter(mapping -> mapping.supports(type))
                     .findFirst()
                     .orElseThrow(() -> new IllegalArgumentException("Mapping has no suitable type: " + type));
    }

    @SuppressWarnings("unchecked")
    private <T> Mapper<T, S> mapper(final Type<T> type) {
        return mappers.computeIfAbsent(type, this::newMapper);
    }

    <T> Mapper<T, S> newMapper(final Type<T> type) {
        //noinspection unchecked
        return MISSING;
    }

    private boolean supports(final Type<?> type) {
        return MISSING != mapper(type);
    }

    private static class Boolable extends Mapping<Boolean> {}

    private static class Numerable extends Mapping<BigDecimal> {}

    private static class Stringable extends Mapping<String> {}

    private static class Listable extends Mapping<Collection<? extends Json.Value>> {}

    private static class Mappable extends Mapping<Map<String, ? extends Json.Value>> {

        @Override
        <T> Mapper<T, Map<String, ? extends Json.Value>> newMapper(final Type<T> type) {
            if (type.core().isRecord()) {
                final Function<Map<String, ? extends Json.Value>, T> decoding = map -> {
                    final Map<String, Object> stage = map.entrySet().stream()
                                                         .map(entry -> decode(entry))
                                                         .collect(FinalMap.collector());
                    return (T) Metis.toRecord((Type) type, stage);
                };
                final Function<T, Map<String, ? extends Json.Value>> encoding = rec -> {
                    throw new UnsupportedOperationException("not implemented yet");
                };
                return new Mapper<>(Category.MAPPABLE, encoding, decoding);
            } else {
                return null;
            }
        }

        private Map.Entry<String, Object> decode(final Map.Entry<String, ? extends Json.Value> entry) {
            throw new UnsupportedOperationException("not implemented yet");
        }
    }
}
