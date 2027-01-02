package de.team33.patterns.json.proton;

import de.team33.patterns.collection.mneme.FinalList;
import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;
import java.util.stream.IntStream;

final class Arrays implements Proton.Support {

    static final Proton.Support SUPPORT = new Arrays();

    private Arrays() {
    }

    private static <T> Codec<T, Json.Value> codec(final Type<T> arrType, final Type<?> elmType) {
        return Codec.staged(stage1(elmType), Codex.JSON_ARRAY);
    }

    private static <T> Codec<T, Collection<Json.Value>> stage1(final Type<?> elmType) {
        return Codec.combo(array -> encode(array, elmType), stage -> decode(stage, elmType));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> T decode(final Collection<Json.Value> stage, final Type elmType) {
        final int length = stage.size();
        final Object array = Array.newInstance(elmType.core(), length);
        final Iterator<Json.Value> iterator = stage.iterator();
        for (int index = 0; index < length; ++index) {
            Array.set(array, index, Proton.decode(elmType, iterator.next()));
        }
        return (T) array;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Collection<Json.Value> encode(final Object array, final Type elmType) {
        return IntStream.range(0, Array.getLength(array))
                        .mapToObj(index -> Array.get(array, index))
                        .map(elm -> Proton.encode(elmType, elm))
                        .collect(FinalList.collector());
    }

    @SuppressWarnings("ReturnOfNull")
    @Override
    public <T> Codec<T, Json.Value> codec(final Type<T> type) {
        return type.core().isArray() ? codec(type, type.actualParameters().get(0)) : null;
    }
}
