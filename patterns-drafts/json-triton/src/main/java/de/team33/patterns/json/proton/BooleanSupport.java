package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;

interface BooleanSupport extends StagingSupport<Boolean> {

    @Override
    default Json.Value postEncode(final Boolean stage) {
        return Json.value(stage);
    }

    @Override
    default Boolean preDecode(final Json.Value value) {
        return value.asBoolean();
    }
}
