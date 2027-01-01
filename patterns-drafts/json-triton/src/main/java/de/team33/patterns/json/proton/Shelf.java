package de.team33.patterns.json.proton;

import java.util.HashMap;
import java.util.Map;

class Shelf {

    @SuppressWarnings("rawtypes")
    private final Map<Key, Object> backing;

    private Shelf(final Builder builder) {
        this.backing = Map.copyOf(builder.backing);
    }

    static Builder builder() {
        return new Builder();
    }

    @SuppressWarnings("unchecked")
    final <R> R get(final Key<?, R> key) {
        return (R) backing.get(key);
    }

    @FunctionalInterface
    interface Key<C, T> {

        C core();
    }

    static class Builder {

        @SuppressWarnings("rawtypes")
        private final Map<Key, Object> backing = new HashMap<>();

        final <T> Builder put(final Key<?, T> key, final T value) {
            backing.put(key, value);
            return this;
        }
    }
}
