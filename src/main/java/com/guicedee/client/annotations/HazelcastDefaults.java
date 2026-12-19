package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface HazelcastDefaults {
    @PropertyKey("HAZELCAST_CLIENT_ENABLED")
    String clientEnabled() default PropertyKey.INHERIT;

    @PropertyKey("GROUP_NAME")
    String groupName() default PropertyKey.INHERIT;

    @PropertyKey("CLIENT_ADDRESS")
    String clientAddress() default PropertyKey.INHERIT;
}
