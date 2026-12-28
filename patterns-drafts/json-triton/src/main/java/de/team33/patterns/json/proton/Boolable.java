package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.util.function.Function;

final class Boolable {

    @SuppressWarnings("AnonymousInnerClassWithTooManyMethods")
    static final Mapping.Support SUPPORT = new Mapping.Support() {

        @Override
        public boolean supports(final Type<?> type) {
            return Boolean.class.equals(type.core());
        }

        @Override
        public <T> Function<T, Json.Value> encoder(final Type<T> type) {
            return t -> Json.value((Boolean) t);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> Function<Json.Value, T> decoder(final Type<T> type) {
            return value -> (T) value.asBoolean();
        }
    };

    private Boolable() {}
}
