package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface DeploymentDefaults {
    @PropertyKey("VERTX_VERTICLE_CLASS_LOADER")
    String classLoader() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_VERTICLE_CONFIG")
    String config() default PropertyKey.INHERIT;
}
