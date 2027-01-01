package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;

interface JsonCodec<M> extends Codec<M, Json.Value> {

    // JsonCodec<Void> NULL = combo("NULL", v -> Json.NULL, v -> null);
    JsonCodec<Boolean> BOOLEAN = combo("BOOLEAN", Json::value, Json.Value::asBoolean);
    JsonCodec<BigDecimal> NUMBER = combo("NUMBER", Json::value, Json.Value::asBigDecimal);
    JsonCodec<String> STRING = combo("STRING", Json::value, Json.Value::asString);
    JsonCodec<Collection<Json.Value>> ARRAY = combo("ARRAY", Json::value, Json.Value::asList);
    JsonCodec<Map<String, Json.Value>> OBJECT = combo("OBJECT", Json::value, Json.Value::asMap);

    @SuppressWarnings("AnonymousInnerClassWithTooManyMethods")
    static <M> JsonCodec<M> combo(final String name,
                                  final Function<? super M, ? extends Json.Value> encoder,
                                  final Function<? super Json.Value, ? extends M> decoder) {
        return new JsonCodec<M>() {

            @Override
            public Json.Value encode(final M model) {
                return encoder.apply(model);
            }

            @Override
            public M decode(final Json.Value format) {
                return decoder.apply((Json.Value) format);
            }

            @Override
            public String toString() {
                return name;
            }
        };
    }
}
