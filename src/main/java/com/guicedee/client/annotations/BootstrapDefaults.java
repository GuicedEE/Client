package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface BootstrapDefaults {
    @PropertyKey("GUICEDEE_SCAN_THREADS")
    String scanThreads() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_SCAN_PACKAGES")
    String scanPackages() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_SCAN_INCLUDE_MODULES")
    String scanIncludeModules() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_PROCESS_CONFIG_MODULE")
    String processConfigModule() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_FAILED_STARTUP_CLEANUP_SECONDS")
    String failedStartupCleanupSeconds() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_KOTLIN_SHUTDOWN_TIMEOUT_SECONDS")
    String kotlinShutdownTimeoutSeconds() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_DIAGNOSTICS_DIR")
    String diagnosticsDir() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.spi.failureDiagnostic")
    String spiFailureDiagnostic() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_LOG_DIRECTORY")
    String logDirectory() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_STARTUP_TIMEOUT_SECONDS")
    String startupTimeoutSeconds() default PropertyKey.INHERIT;
}
