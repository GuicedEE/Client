package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface PersistenceDefaults {
    @PropertyKey("GUICEDEE_PERSISTENCE_XML_PARSER")
    String xmlParser() default PropertyKey.INHERIT;

    @PropertyKey("GUICEDEE_PERSISTENCE_XML_MAX_BYTES")
    String xmlMaxBytes() default PropertyKey.INHERIT;

    @PropertyKey("hibernate.accessor.strategy")
    String hibernateAccessorStrategy() default PropertyKey.INHERIT;

    @PropertyKey("guicedee.persistence.optimize_enhanced_entities")
    String optimizeEnhancedEntities() default PropertyKey.INHERIT;

    @PropertyKey("hibernate.reactive")
    String hibernateReactive() default PropertyKey.INHERIT;

    @PropertyKey("DB_URL")
    String dbUrl() default PropertyKey.INHERIT;

    @PropertyKey("DB_USER")
    String dbUser() default PropertyKey.INHERIT;

    @PropertyKey("DB_PASSWORD")
    String dbPassword() default PropertyKey.INHERIT;
}
