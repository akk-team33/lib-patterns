package de.team33.patterns.json.proton;

import de.team33.patterns.json.charon.Json;

interface StringSupport extends StagingSupport<String> {

    @Override
    default Json.Value postEncode(final String stage) {
        return Json.value(stage);
    }

    @Override
    default String preDecode(final Json.Value value) {
        return value.asString();
    }
}
