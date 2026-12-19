package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface VertxDefaults {
    @PropertyKey("VERTX_ADDRESS_RESOLVER_OPTIONS")
    String addressResolverOptions() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENT_BUS_OPTIONS")
    String eventBusOptions() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_FILE_SYSTEM_OPTIONS")
    String fileSystemOptions() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_METRICS_OPTIONS")
    String metricsOptions() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_TRACING_OPTIONS")
    String tracingOptions() default PropertyKey.INHERIT;
}
