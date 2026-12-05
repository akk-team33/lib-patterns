package de.team33.patterns.json.triton.mapping;

import de.team33.patterns.json.charon.Json;

import java.util.function.Function;

public class Mapper<T, S> {

    private final Category<S> category;
    private final Function<T, S> encoding;
    private final Function<S, T> decoding;

    Mapper(final Category<S> category, final Function<T, S> encoding, final Function<S, T> decoding) {
        this.category = category;
        this.encoding = encoding;
        this.decoding = decoding;
    }

    public final Category<S> category() {
        return category;
    }

    public final Json.Value encode(final T value) {
        final S stage = encoding.apply(value);
        return category.encoding().apply(stage);
    }

    public final T decode(final Json.Value value) {
        final S stage = category.decoding().apply(value);
        return decoding.apply(stage);
    }
}
