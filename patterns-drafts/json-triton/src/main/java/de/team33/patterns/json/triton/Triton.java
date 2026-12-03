package de.team33.patterns.json.triton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.json.triton.mapping.Mapping;
import de.team33.patterns.json.triton.staging.Stringable;
import de.team33.patterns.typing.proteus.Type;

import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A utility to convert between {@linkplain Record Records} and JSON-formatted {@linkplain String Strings}.
 *
 * @see de.team33.patterns.json.triton package
 */
public final class Triton {

    private static final RenderOption[] EMPTY_OPTIONS = {};

    private Triton() {
    }

    /**
     * Returns a JSON-formatted {@link String} representation of the given <em>source</em>.
     *
     * @see de.team33.patterns.json.triton package
     */
    public static String toJson(final Record source) {
        return toJson(source, EMPTY_OPTIONS);
    }

    /**
     * Returns a JSON-formatted {@link String} representation of the given <em>source</em>
     * using given rendering <em>options</em>.
     *
     * @see RenderOption
     * @see de.team33.patterns.json.triton package
     */
    @SuppressWarnings("OverloadedVarargsMethod")
    public static String toJson(final Record source, final RenderOption... options) {
        final Json.Value value = Generalizer.map(source);
        final var jsonOptions = Stream.of(options).map(RenderOption::jsonOption).collect(Collectors.toSet());
        return Json.render(value, jsonOptions);
    }

    /**
     * Returns a new instance of the given <em>recordType</em>, parsed from the given <em>json</em> {@link String}.
     *
     * @param <T> The record type.
     * @see de.team33.patterns.json.triton package
     */
    public static <T extends Record> T toRecord(final Class<T> recordType, final String json) {
        return toRecord(Type.of(recordType), json);
    }

    /**
     * Returns a new instance of the given <em>recordType</em>, parsed from the given <em>json</em> {@link String}.
     *
     * @param <T> The record type.
     * @see de.team33.patterns.json.triton package
     */
    @SuppressWarnings("unchecked")
    public static <T extends Record> T toRecord(final Type<T> recordType, final String json) {
        final Json.Value value = Json.parse(json);
        final Object result = Resolver.resolve(recordType, value);
        return (T) result;
    }

    /**
     * Allows to customize the {@link Mapping} of a <em>'stringable'</em> type.
     * <p>
     * <b>NOTE</b> that you can only customize the mapping of a particular type as long as it has not been
     * previously applied or customized.
     *
     * @param type     the {@link Class} representation of the type whose {@link Mapping} is to be customized.
     * @param operator an {@linkplain UnaryOperator operator} that customizes a {@link Mapping}.
     * @param <T>      the type whose {@link Mapping} is to be customized.
     * @throws IllegalStateException if you try to customize the mapping of a particular type
     *                               after it has already been applied or customized.
     * @see de.team33.patterns.json.triton package
     */
    public static <T> void setup(final Class<T> type, final UnaryOperator<Mapping<T, String>> operator) {
        Stringable.setup(type, operator);
    }
}
