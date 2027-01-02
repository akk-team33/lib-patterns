package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import static de.team33.patterns.json.proton.Util.cast;

final class Booleans implements Proton.Support {

    static final Proton.Support SUPPORT = new Booleans();

    private static final Codec<Boolean, Json.Value> CODEC = Codec.setup(Json::value, Json.Value::asBoolean);

    private Booleans() {}

    @SuppressWarnings("ReturnOfNull")
    @Override
    public <T> Codec<T, Json.Value> codec(final Type<T> type) {
        return Boolean.class.equals(type.core()) ? cast(CODEC) : null;
    }
}
