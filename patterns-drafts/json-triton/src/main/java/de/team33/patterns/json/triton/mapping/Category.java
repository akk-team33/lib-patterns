package de.team33.patterns.json.triton.mapping;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;

public class Category<T> {

    public static final Category<Boolean> BOOLABLE =
            new Category<>("BOOLABLE", Boolean.class, Json::value, Json.Value::asBoolean);
    public static final Category<BigDecimal> NUMERABLE =
            new Category<>("NUMERABLE", BigDecimal.class, Json::value, Json.Value::asBigDecimal);
    public static final Category<String> STRINGABLE =
            new Category<>("STRINGABLE", String.class, Json::value, Json.Value::asString);
    public static final Category<Collection<? extends Json.Value>> LISTABLE =
            new Category<>("LISTABLE", new Type<>() {}, Json::value, Json.Value::asList);
    public static final Category<Map<String, ? extends Json.Value>> MAPPABLE =
            new Category<>("MAPPABLE", new Type<>() {}, Json::value, Json.Value::asMap);

    private final String name;
    private final Type<T> stageType;
    private final Function<T, Json.Value> encoding;
    private final Function<Json.Value, T> decoding;

    private Category(final String name, final Class<T> stageType,
                     final Function<T, Json.Value> encoding,
                     final Function<Json.Value, T> decoding) {
        this(name, Type.of(stageType), encoding, decoding);
    }

    private Category(final String name, final Type<T> stageType,
                     final Function<T, Json.Value> encoding,
                     final Function<Json.Value, T> decoding) {
        this.name = name;
        this.stageType = stageType;
        this.encoding = encoding;
        this.decoding = decoding;
    }

    public final Type<T> stageType() {
        return stageType;
    }

    public final Function<T, Json.Value> encoding() {
        return encoding;
    }

    public final Function<Json.Value, T> decoding() {
        return decoding;
    }

    public final String toString() {
        return name;
    }
}
