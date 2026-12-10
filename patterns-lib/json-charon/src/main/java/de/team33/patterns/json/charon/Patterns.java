package de.team33.patterns.json.charon;

import java.util.regex.Pattern;

final class Patterns {

    static final Pattern ANY_CHAR = Pattern.compile(".");
    static final Pattern WHITESPACE = Pattern.compile("\\s*");
    static final Pattern LINE_BREAK = Pattern.compile("\\r\\n|\\r|\\n");
    static final Pattern START_VALUE = Pattern.compile("[{\\[\"nft0-9-]");
    static final Pattern NULL = Pattern.compile("null");
    static final Pattern BOOLEAN = Pattern.compile("true|false");
    static final Pattern NUMBER = Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");

    private Patterns() {}
}
