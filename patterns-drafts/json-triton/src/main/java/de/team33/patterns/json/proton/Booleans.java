package de.team33.patterns.json.proton;

import de.team33.patterns.typing.proteus.Type;

import java.util.function.Function;

final class Booleans implements BooleanSupport {

    static final Mapping.Support SUPPORT = new Booleans();

    private Booleans() {}

    @Override
    public <T> Function<T, Boolean> preEncoder(final Type<T> type) {
        return t -> (Boolean) t;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> Function<Boolean, T> postDecoder(final Type<T> type) {
        return b -> (T) b;
    }

    @Override
    public boolean supports(final Type<?> type) {
        return Boolean.class.equals(type.core());
    }
}
