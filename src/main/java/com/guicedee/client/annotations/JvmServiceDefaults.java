package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Opt in to process-wide JVM defaults for libraries that read system properties
 * directly. Only specified members are installed, before library initialization.
 * Existing JVM values win. Libraries may cache these flags at first use.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface JvmServiceDefaults {
    @PropertyKey("guice_include_stack_traces")
    String includeStackTraces() default PropertyKey.INHERIT;

    @PropertyKey("guice_custom_class_loading")
    String customClassLoading() default PropertyKey.INHERIT;

    @PropertyKey("guice_check_nullable_provides_params")
    String checkNullableProvidesParams() default PropertyKey.INHERIT;

    @PropertyKey("guice_bytecode_gen_option")
    String bytecodeGenOption() default PropertyKey.INHERIT;

    @PropertyKey("guice_colorize_error_messages")
    String colorizeErrorMessages() default PropertyKey.INHERIT;

    @PropertyKey("guice_startup_diagnostics")
    String startupDiagnostics() default PropertyKey.INHERIT;

    @PropertyKey("TERM")
    String terminal() default PropertyKey.INHERIT;

    @PropertyKey("javax.cache.spi.CachingProvider")
    String cachingProvider() default PropertyKey.INHERIT;

    @PropertyKey("keycloak.jsonPrettyPrint")
    String jsonPrettyPrint() default PropertyKey.INHERIT;

    @PropertyKey("keycloak.jsonEnableJacksonModuleDiscovery")
    String jsonEnableJacksonModuleDiscovery() default PropertyKey.INHERIT;

    @PropertyKey("gnu.io.rxtx.SerialPorts")
    String serialPorts() default PropertyKey.INHERIT;

    @PropertyKey("gnu.io.rxtx.ParallelPorts")
    String parallelPorts() default PropertyKey.INHERIT;

    @PropertyKey("gnu.io.rxtx.NoVersionOutput")
    String noVersionOutput() default PropertyKey.INHERIT;
}
