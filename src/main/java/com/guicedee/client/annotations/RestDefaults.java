package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface RestDefaults {
    @PropertyKey("REST_CONTEXT_PATH")
    String contextPath() default PropertyKey.INHERIT;

    @PropertyKey("REST_APPLICATION_CLASS")
    String applicationClass() default PropertyKey.INHERIT;
}
