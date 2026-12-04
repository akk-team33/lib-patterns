package de.team33.patterns.json.triton;

import de.team33.patterns.json.charon.Json;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Defines options for JSON rendering.
 */
public enum RenderOption {

    /**
     * Causes {@code null} values to be skipped during rendering of JSON objects.
     * <p>
     * By default, {@code null} values will be rendered.
     */
    SKIP_NULL(Json.Option.SKIP_NULL),

    /**
     * Causes JSON objects to be rendered in a single line.
     * <p>
     * By default, JSON objects are rendered in multi-line format.
     */
    INLINE_OBJECT(Json.Option.INLINE_OBJECT),

    /**
     * Causes JSON arrays to be rendered in multi-line format.
     * <p>
     * By default, JSON arrays are rendered in a single line.
     */
    FORMAT_ARRAY(Json.Option.FORMAT_ARRAY);

    private final Json.Option jsonOption;

    RenderOption(final Json.Option jsonOption) {
        this.jsonOption = jsonOption;
    }

    static Set<Json.Option> jsonOptions(final RenderOption[] options) {
        return Stream.of(options).map(RenderOption::jsonOption).collect(Collectors.toUnmodifiableSet());
    }

    Json.Option jsonOption() {
        return jsonOption;
    }
}
