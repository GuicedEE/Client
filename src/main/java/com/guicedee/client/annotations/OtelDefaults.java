package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface OtelDefaults {
    @PropertyKey("OTEL_EXPORTER_OTLP_ENDPOINT")
    String otelExporterOtlpEndpoint() default PropertyKey.INHERIT;

    @PropertyKey("OTEL_EXPORTER_OTLP_TRACES_ENDPOINT")
    String otelExporterOtlpTracesEndpoint() default PropertyKey.INHERIT;

    @PropertyKey("OTEL_EXPORTER_OTLP_LOGS_ENDPOINT")
    String otelExporterOtlpLogsEndpoint() default PropertyKey.INHERIT;
}
