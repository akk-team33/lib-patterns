package de.team33.patterns.json.triton.mapping;

import de.team33.patterns.exceptional.dione.XFunction;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public final class Stringable {

    public static final Stringable INSTANCE = new Stringable();
    private static final List<Class<?>> STRING_CLASSES =
            List.of(CharSequence.class, String.class);
    private static final Comparator<Class<?>> CLASS_ORDER =
            Comparator.comparing(STRING_CLASSES::indexOf);
    private static final Comparator<Constructor<?>> CONSTRUCTOR_ORDER =
            Comparator.comparing(Stringable::cntrctrPrmtrClass, CLASS_ORDER);
    private static final Comparator<Method> METHOD_ORDER =
            Comparator.comparing(Stringable::methodPrmtrClass, CLASS_ORDER)
                      .thenComparing(Method::getName, String::compareToIgnoreCase)
                      .thenComparing(Method::getName, String::compareTo);

    @SuppressWarnings("rawtypes")
    private final Map<Class, Mapping> mappings;

    private Stringable() {
        this.mappings = new ConcurrentHashMap<>();
    }

    private static <T> Mapping<T> setup(final Class<T> type, final Mapping<T> found, final Mapping<T> intended) {
        if (null == found) {
            return Objects.requireNonNull(intended, "<intended> is null");
        } else {
            throw new IllegalStateException("A mapping already exists for " + type);
        }
    }

    @SuppressWarnings("ReturnOfNull")
    private static <T> Mapping<T> newMapping(final Class<T> type) {
        final XFunction<String, T, Exception> decoder = newMethod(type);
        return (null == decoder) ? null : new Mapping<>(Object::toString, decoder);
    }

    private static <T> XFunction<String, T, Exception> newMethod(final Class<T> type) {
        return STRING_CLASSES.stream()
                             .map(stringClass -> constructor(type, stringClass))
                             .filter(Objects::nonNull)
                             .filter(constructor -> Modifier.isPublic(constructor.getModifiers()))
                             .max(CONSTRUCTOR_ORDER)
                             .map(Stringable::toMethod)
                             .orElseGet(() -> newStaticMethod(type));
    }

    private static <T> XFunction<String, T, Exception> newStaticMethod(final Class<T> type) {
        return Stream.of(type.getDeclaredMethods())
                     .filter(method -> Modifier.isStatic(method.getModifiers()))
                     .filter(method -> Modifier.isPublic(method.getModifiers()))
                     .filter(method -> type.equals(method.getReturnType()))
                     .filter(method -> method.getParameterCount() == 1)
                     .filter(method -> STRING_CLASSES.contains(method.getParameterTypes()[0]))
                     .max(METHOD_ORDER)
                     .map(Stringable::<T>toMethod)
                     .orElse(null);
    }

    @SuppressWarnings("BoundedWildcard")
    private static <T> XFunction<String, T, Exception> toMethod(final Constructor<T> constructor) {
        return constructor::newInstance;
    }

    @SuppressWarnings("unchecked")
    private static <T> XFunction<String, T, Exception> toMethod(final Method method) {
        return parameter -> (T) method.invoke(null, parameter);
    }

    private static Class<?> cntrctrPrmtrClass(final Constructor<?> constructor) {
        return constructor.getParameterTypes()[0];
    }

    private static Class<?> methodPrmtrClass(final Method method) {
        return method.getParameterTypes()[0];
    }

    @SuppressWarnings("ReturnOfNull")
    private static <T> Constructor<T> constructor(final Class<T> tClass, final Class<?> pClass) {
        try {
            return tClass.getDeclaredConstructor(pClass);
        } catch (final NoSuchMethodException ignored) {
            return null;
        }
    }

    public final <T> T decode(final Class<T> type, final String parameter) {
        return mapping(type).decode(parameter);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public final <T> String encode(final T source) {
        return mapping((Class) source.getClass()).encode(source);
    }

    public final boolean supports(final Class<?> type) {
        return null != mapping(type);
    }

    @SuppressWarnings("unchecked")
    public final <T> void setup(final Class<T> type,
                                final XFunction<T, String, ?> encoder,
                                final XFunction<String, T, ?> decoder) {
        mappings.compute(type, (key, value) -> setup(key, value, new Mapping<>(encoder, decoder)));
    }

    @SuppressWarnings("unchecked")
    private <T> Mapping<T> mapping(final Class<T> type) {
        return mappings.computeIfAbsent(type, Stringable::newMapping);
    }

    private record Mapping<T>(XFunction<T, String, ?> encoder, XFunction<String, T, ?> decoder) {

        Mapping {
            Objects.requireNonNull(encoder, "<encoder> is null");
            Objects.requireNonNull(decoder, "<decoder> is null");
        }

        final T decode(final String encoded) {
            try {
                return decoder.apply(encoded);
            } catch (final Exception e) {
                throw new IllegalStateException("cannot decode '%s'".formatted(encoded), e);
            }
        }

        final String encode(final T source) {
            try {
                return encoder.apply(source);
            } catch (final Exception e) {
                final Class<?> sourceClass = (null == source) ? null : source.getClass();
                throw new IllegalStateException("cannot encode an instance of %s as String".formatted(sourceClass), e);
            }
        }
    }
}
