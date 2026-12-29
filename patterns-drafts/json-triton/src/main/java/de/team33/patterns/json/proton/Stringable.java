package de.team33.patterns.json.proton;

import de.team33.patterns.exceptional.dione.XFunction;
import de.team33.patterns.json.charon.Json;
import de.team33.patterns.typing.proteus.Type;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Stream;

@SuppressWarnings("BoundedWildcard")
final class Stringable implements Mapping.Support {

    @SuppressWarnings("rawtypes")
    private static final Map<Class, Codec> CACHE = new ConcurrentHashMap<>();

    static final Mapping.Support SUPPORT = new Stringable();

    static {
        setup(String.class, s -> s, s -> s);
        setup(Character.class, c -> Character.toString(c), Stringable::toCharacter);
        setup(Class.class, Class::getName, Class::forName);
    }

    private Stringable() {}

    private static char toCharacter(final String s) {
        if (1 == s.length()) {
            return s.charAt(0);
        } else {
            throw new IllegalArgumentException("Expected a String of length 1 - but was \"%s\"".formatted(s));
        }
    }

    private static <T> void setup(final Class<T> type,
                                  final Function<T, String> encoder,
                                  final XFunction<String, T, ?> decoder) {
        CACHE.put(type, new Codec<>(encoder, decoder));
    }

    @SuppressWarnings("unchecked")
    private static <T> Codec<T> codec(final Type<T> type) {
        return CACHE.computeIfAbsent(type.core(), Stringable::newCodec);
    }

    private static final List<Class<?>> PRMTR_CLASSES =
            List.of(CharSequence.class, String.class);
    private static final Comparator<Class<?>> CLASS_ORDER =
            Comparator.comparing(PRMTR_CLASSES::indexOf);
    private static final Comparator<Constructor<?>> CONSTRUCTOR_ORDER =
            Comparator.comparing(constructor -> constructor.getParameterTypes()[0], CLASS_ORDER);
    private static final Comparator<Method> METHOD_ORDER =
            Comparator.comparing((Method method) -> method.getParameterTypes()[0], CLASS_ORDER)
                      .thenComparing(Method::getName, String::compareToIgnoreCase)
                      .thenComparing(Method::getName, String::compareTo);

    private static <T> Codec<T> newCodec(final Class<T> type) {
        if (type.isEnum()) {
            return rawEnumCodec(type);
        } else {
            return Optional.ofNullable(newDecoder(type))
                           .map(decoder -> new Codec<>(Object::toString, decoder))
                           .orElse(null);
        }
    }

    private static <T> XFunction<String, T, ?> newDecoder(final Class<T> type) {
        //noinspection unchecked
        return Stream.of(type.getConstructors())
                     .filter(constructor -> constructor.getParameterCount() == 1)
                     .filter(constructor -> PRMTR_CLASSES.contains(constructor.getParameterTypes()[0]))
                     .max(CONSTRUCTOR_ORDER)
                     .map(constructor -> (Constructor<T>) constructor)
                     .map(Stringable::newDecoder)
                     .orElseGet(() -> newFactory(type));
    }

    private static <T> XFunction<String, T, Exception> newFactory(final Class<T> type) {
        return Stream.of(type.getMethods())
                     .filter(method -> Modifier.isStatic(method.getModifiers()))
                     .filter(method -> type.equals(method.getReturnType()))
                     .filter(method -> method.getParameterCount() == 1)
                     .filter(method -> PRMTR_CLASSES.contains(method.getParameterTypes()[0]))
                     .max(METHOD_ORDER)
                     .map(Stringable::<T>newFactory)
                     .orElse(null);
    }

    @SuppressWarnings("unchecked")
    private static <T> XFunction<String, T, Exception> newFactory(final Method method) {
        return s -> (T) method.invoke(null, s);
    }

    private static <T> XFunction<String, T, Exception> newDecoder(final Constructor<T> constructor) {
        return constructor::newInstance;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> Codec<T> rawEnumCodec(final Class type) {
        return newEnumCodec(type);
    }

    private static <T extends Enum<T>> Codec<T> newEnumCodec(final Class<T> type) {
        return new Codec<>(Enum::name, name -> Enum.valueOf(type, name));
    }

    private static <T> Json.Value encode(final T t, final Function<T, String> encoder) {
        return Json.value(encoder.apply(t));
    }

    private static <T> T decode(final Json.Value value, final Type<T> type, final XFunction<String, T, ?> decoder) {
        final String s = value.asString();
        try {
            return decoder.apply(s);
        } catch (final Exception e) {
            throw new IllegalArgumentException(("Cannot map JSON to target type:%n" +
                                                "- JSON type:   %s%n" +
                                                "- JSON value:  %s%n" +
                                                "- target type: %s%n").formatted(value.type(), value, type), e);
        }
    }

    @Override
    public boolean supports(final Type<?> type) {
        return null != codec(type);
    }

    @Override
    public <T> Function<T, Json.Value> encoder(final Type<T> type) {
        return t -> encode(t, codec(type).encoder);
    }

    @Override
    public <T> Function<Json.Value, T> decoder(final Type<T> type) {
        return value -> decode(value, type, codec(type).decoder);
    }

    private record Codec<T>(Function<T, String> encoder, XFunction<String, T, ?> decoder) {}
}
