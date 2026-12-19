package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface LoggingDefaults {
    @PropertyKey("LOG_PATTERN")
    String logPattern() default PropertyKey.INHERIT;

    @PropertyKey("LOG_PATTERN_HIGHLIGHT")
    String logPatternHighlight() default PropertyKey.INHERIT;

    @PropertyKey("LOG_LEVEL")
    String logLevel() default PropertyKey.INHERIT;

    @PropertyKey("DEBUG")
    String debug() default PropertyKey.INHERIT;

    @PropertyKey("TRACE")
    String trace() default PropertyKey.INHERIT;

    @PropertyKey("CLOUD")
    String cloud() default PropertyKey.INHERIT;
}
