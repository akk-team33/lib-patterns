package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;

import java.math.BigDecimal;

interface DecimalSupport extends StagingSupport<BigDecimal> {

    @Override
    default Json.Value postEncode(final BigDecimal stage) {
        return Json.value(stage);
    }

    @Override
    default BigDecimal preDecode(final Json.Value value) {
        return value.asBigDecimal();
    }
}
