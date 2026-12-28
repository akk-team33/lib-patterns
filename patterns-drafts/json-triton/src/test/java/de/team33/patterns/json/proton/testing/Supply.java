package de.team33.patterns.json.proton.testing;

import de.team33.patterns.arbitrary.mimas.Generator;

import java.math.BigDecimal;
import java.time.Instant;

public class Supply extends Generator.Basic {

    public final BigDecimal anyBigDecimal() {
        return new BigDecimal(Double.toString(anyDouble()));
    }

    public final Instant anyInstant() {
        return Instant.now().plusMillis(anyInt());
    }
}
