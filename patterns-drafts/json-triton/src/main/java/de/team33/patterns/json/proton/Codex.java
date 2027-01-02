package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

final class Codex {

    static final Codec<Boolean, Json.Value> JSON_BOOLEAN =
            Codec.combo(Json::value, Json.Value::asBoolean);
    static final Codec<BigDecimal, Json.Value> JSON_NUMBER =
            Codec.combo(Json::value, Json.Value::asBigDecimal);
    static final Codec<String, Json.Value> JSON_STRING =
            Codec.combo(Json::value, Json.Value::asString);
    static final Codec<Collection<Json.Value>, Json.Value> JSON_ARRAY =
            Codec.combo(Json::value, Json.Value::asList);
    static final Codec<Map<String, Json.Value>, Json.Value> JSON_OBJECT =
            Codec.combo(Json::value, Json.Value::asMap);

    private Codex() {}
}
