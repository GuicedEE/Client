package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface SwaggerUiDefaults {
    @PropertyKey("guicedee.swaggerui.cache.enabled")
    String cacheEnabled() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.swaggerui.cache.maxAgeSeconds")
    String cacheMaxAgeSeconds() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.swaggerui.enabled")
    String enabled() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.swaggerui.route")
    String route() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.swaggerui.resourceRoot")
    String resourceRoot() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.swaggerui.filesReadOnly")
    String filesReadOnly() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.swaggerui.directoryListing")
    String directoryListing() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.swaggerui.indexPage")
    String indexPage() default PropertyKey.INHERIT;
}
