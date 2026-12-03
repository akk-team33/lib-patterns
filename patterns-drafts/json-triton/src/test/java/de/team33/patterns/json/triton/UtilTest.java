package de.team33.patterns.json.triton;

import de.team33.patterns.json.triton.common.Util;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

class UtilTest {

    @Test
    final void typeName() {
        assertNull(Util.typeName(null));
    }
}