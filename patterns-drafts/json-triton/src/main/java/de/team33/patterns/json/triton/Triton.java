package de.team33.patterns.json.triton;

import de.team33.patterns.exceptional.dione.XFunction;
import de.team33.patterns.json.charon.Json;
import de.team33.patterns.json.triton.mapping.Mapping;
import de.team33.patterns.json.triton.mapping.Stringable;
import de.team33.patterns.typing.proteus.Type;

import java.util.Set;

/**
 * A utility to convert between {@linkplain Record Records} and JSON-formatted {@linkplain String Strings}.
 *
 * @see de.team33.patterns.json.triton package
 */
public final class Triton {

    private Triton() {
    }

    /**
     * Returns a JSON-formatted {@link String} representation of the given <em>source</em>
     * using given rendering <em>options</em>.
     *
     * @see RenderOption
     * @see de.team33.patterns.json.triton package
     */
    public static <R extends Record> String encode(final Type<R> type, final R source, final RenderOption... options) {
        final Set<Json.Option> jsonOptions = RenderOption.jsonOptions(options);
        //final Json.Value value = Generalizer.map(source);
        final Json.Value value = Mapping.encode(type, source);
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
     * Allows to customize the mapping of a <em>'stringable'</em> type.
     * <p>
     * <b>NOTE</b> that you can only customize the mapping of a particular type as long as it has not been
     * previously applied or customized.
     *
     * @param <T>      the type whose mapping is to be customized.
     * @throws IllegalStateException if you try to customize the mapping of a particular type
     *                               after it has already been applied or customized.
     * @see de.team33.patterns.json.triton package
     */
    public static <T> void setup(final Class<T> type,
                                 final XFunction<T, String, ?> encoder,
                                 final XFunction<String, T, ?> decoder) {
        Stringable.INSTANCE.setup(type, encoder, decoder);
    }
}
