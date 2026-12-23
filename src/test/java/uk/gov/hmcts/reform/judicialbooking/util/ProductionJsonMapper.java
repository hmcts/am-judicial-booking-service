package uk.gov.hmcts.reform.judicialbooking.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.ConstructorDetector;
import tools.jackson.databind.json.JsonMapper;

/**
 * Recreates the Boot MVC {@link JsonMapper} settings used by this service:
 * {@code NON_NULL} inclusion, Boot 3 constructor detection, and omitted-primitive defaults.
 */
public final class ProductionJsonMapper {

    private ProductionJsonMapper() {
    }

    public static JsonMapper create() {
        return JsonMapper.builder()
            .changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(JsonInclude.Include.NON_NULL))
            .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .constructorDetector(
                ConstructorDetector.DEFAULT.withAllowImplicitWithDefaultConstructor(false)
            )
            .build();
    }
}
