package de.team33.patterns.json.triton.common;

public final class Util {

    private Util() {
    }

    @SuppressWarnings("ReturnOfNull")
    public static String typeName(final Object obj) {
        return (null == obj) ? null : obj.getClass().getCanonicalName();
    }
}
