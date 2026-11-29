package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Bootstrap defaults applied by GuiceApplication.run(Application.class) before context creation.
 * System properties, environment variables and dot-env files override these values.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface GuiceOptions {
    DiscoveryMode discoveryMode() default DiscoveryMode.SCAN;

    String logLevel() default "INFO";

    enum DiscoveryMode {
        SCAN,
        SPI
    }
}
