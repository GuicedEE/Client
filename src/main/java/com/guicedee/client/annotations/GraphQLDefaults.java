package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface GraphQLDefaults {
    @PropertyKey("GRAPHQL_HTTP_PATH")
    String httpPath() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHQL_WS_ENABLED")
    String wsEnabled() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHQL_WS_PATH")
    String wsPath() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHIQL_ENABLED")
    String graphiqlEnabled() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHIQL_PATH")
    String graphiqlPath() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHQL_BATCHING_ENABLED")
    String batchingEnabled() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHQL_UPLOADS_ENABLED")
    String uploadsEnabled() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHQL_GATEWAY_ENABLED")
    String gatewayEnabled() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHQL_GATEWAY_ENVIRONMENT")
    String gatewayEnvironment() default PropertyKey.INHERIT;

    @PropertyKey("GRAPHQL_GATEWAY_TIMEOUT_MS")
    String gatewayTimeoutMs() default PropertyKey.INHERIT;
}
