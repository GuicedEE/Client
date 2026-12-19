package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface EventBusDefaults {
    @PropertyKey("VERTX_EVENTBUS_CLUSTER_NODE_METADATA")
    String clusterNodeMetadata() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_ENABLED_SECURE_TRANSPORT_PROTOCOLS")
    String enabledSecureTransportProtocols() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_IDLE_TIMEOUT")
    String idleTimeout() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_IDLE_TIMEOUT_UNIT")
    String idleTimeoutUnit() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_KEY_CERT_OPTIONS")
    String keyCertOptions() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_LOG_ACTIVITY")
    String logActivity() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_READ_IDLE_TIMEOUT")
    String readIdleTimeout() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_RECEIVE_BUFFER_SIZE")
    String receiveBufferSize() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_REUSE_ADDRESS")
    String reuseAddress() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_REUSE_PORT")
    String reusePort() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_SEND_BUFFER_SIZE")
    String sendBufferSize() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_SO_LINGER")
    String soLinger() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_SSL")
    String ssl() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_SSL_ENGINE_OPTIONS")
    String sslEngineOptions() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_SSL_HANDSHAKE_TIMEOUT")
    String sslHandshakeTimeout() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_SSL_HANDSHAKE_TIMEOUT_UNIT")
    String sslHandshakeTimeoutUnit() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_TCP_CORK")
    String tcpCork() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_TCP_FAST_OPEN")
    String tcpFastOpen() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_TCP_KEEP_ALIVE")
    String tcpKeepAlive() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_TCP_NO_DELAY")
    String tcpNoDelay() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_TCP_QUICK_ACK")
    String tcpQuickAck() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_TCP_USER_TIMEOUT")
    String tcpUserTimeout() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_TRAFFIC_CLASS")
    String trafficClass() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_TRUST_OPTIONS")
    String trustOptions() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_USE_ALPN")
    String useAlpn() default PropertyKey.INHERIT;

    @PropertyKey("VERTX_EVENTBUS_WRITE_IDLE_TIMEOUT")
    String writeIdleTimeout() default PropertyKey.INHERIT;
}
