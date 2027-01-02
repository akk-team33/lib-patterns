package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

final class Enums implements Proton.Support {

    static final Proton.Support SUPPORT = new Enums();

    private Enums() {}

    @SuppressWarnings({"rawtypes", "unchecked", "ReturnOfNull"})
    private static <T> Codec<T, Json.Value> codec(final Class core) {
        return core.isEnum() ? enumCodec(core) : null;
    }

    private static <T extends Enum<T>> Codec<T, Json.Value> enumCodec(final Class<T> enumClass) {
        return Codec.staged(Codec.combo(Enum::name, stage -> Enum.valueOf(enumClass, stage)), Codex.JSON_STRING);
    }

    @Override
    public <T> Codec<T, Json.Value> codec(final Type<T> type) {
        return codec(type.core());
    }
}
