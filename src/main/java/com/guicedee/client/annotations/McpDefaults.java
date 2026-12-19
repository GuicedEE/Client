package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface McpDefaults {
    @PropertyKey("MCP_PROTOCOL_REVISION")
    String protocolRevision() default PropertyKey.INHERIT;

    @PropertyKey("MCP_TRANSPORT_MODE")
    String transportMode() default PropertyKey.INHERIT;

    @PropertyKey("MCP_STATEFUL_SESSIONS")
    String statefulSessions() default PropertyKey.INHERIT;

    @PropertyKey("MCP_HTTP_HOST")
    String httpHost() default PropertyKey.INHERIT;

    @PropertyKey("MCP_HTTP_PORT")
    String httpPort() default PropertyKey.INHERIT;

    @PropertyKey("MCP_MAX_REQUEST_BYTES")
    String maxRequestBytes() default PropertyKey.INHERIT;

    @PropertyKey("MCP_RATE_LIMIT_PER_MINUTE")
    String rateLimitPerMinute() default PropertyKey.INHERIT;

    @PropertyKey("MCP_SESSION_TTL_SECONDS")
    String sessionTtlSeconds() default PropertyKey.INHERIT;

    @PropertyKey("MCP_REQUEST_TIMEOUT_MS")
    String requestTimeoutMs() default PropertyKey.INHERIT;

    @PropertyKey("MCP_SSE_HEARTBEAT_SECONDS")
    String sseHeartbeatSeconds() default PropertyKey.INHERIT;

    @PropertyKey("MCP_HTTP_ALLOWED_HOSTS")
    String httpAllowedHosts() default PropertyKey.INHERIT;

    @PropertyKey("MCP_HTTP_ALLOWED_ORIGINS")
    String httpAllowedOrigins() default PropertyKey.INHERIT;

    @PropertyKey("MCP_CURSOR_SECRET")
    String cursorSecret() default PropertyKey.INHERIT;

    @PropertyKey("MCP_MAX_LIST_LIMIT")
    String maxListLimit() default PropertyKey.INHERIT;
}
