package com.guicedee.client.annotations;

import java.lang.annotation.*;

/**
 * Application class or package defaults consumed by Environment.configureApplication.
 * Supply literals, bare property names or placeholders. Omitted members inherit
 * consumer defaults and explicit external settings always take precedence.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.PACKAGE})
public @interface HttpServerDefaults {
    @PropertyKey("HTTP_ACCEPT_BACKLOG")
    String acceptBacklog() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_ACCEPT_UNMASKED_FRAMES")
    String acceptUnmaskedFrames() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_ACTIVITY_LOG_DATA_FORMAT")
    String activityLogDataFormat() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_ALPN_VERSIONS")
    String alpnVersions() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_CLIENT_AUTH")
    String clientAuth() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_COMPRESSION")
    String compression() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_COMPRESSION_CONTENT_SIZE_THRESHOLD")
    String compressionContentSizeThreshold() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_COMPRESSORS")
    String compressors() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_DECODER_INITIAL_BUFFER_SIZE")
    String decoderInitialBufferSize() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_ENABLED_SECURE_TRANSPORT_PROTOCOLS")
    String enabledSecureTransportProtocols() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_HANDLE_100_CONTINUE_AUTOMATICALLY")
    String handle100ContinueAutomatically() default PropertyKey.INHERIT;

    @PropertyKey("HTTP2_CONNECTION_WINDOW_SIZE")
    String http2ConnectionWindowSize() default PropertyKey.INHERIT;

    @PropertyKey("HTTP2_MAX_SMALL_CONTINUATION_FRAMES")
    String http2MaxSmallContinuationFrames() default PropertyKey.INHERIT;

    @PropertyKey("HTTP2_MULTIPLEX_IMPLEMENTATION")
    String http2MultiplexImplementation() default PropertyKey.INHERIT;

    @PropertyKey("HTTP2_RST_FLOOD_MAX_RST_FRAME_PER_WINDOW")
    String http2RstFloodMaxRstFramePerWindow() default PropertyKey.INHERIT;

    @PropertyKey("HTTP2_RST_FLOOD_WINDOW_DURATION")
    String http2RstFloodWindowDuration() default PropertyKey.INHERIT;

    @PropertyKey("HTTP2_RST_FLOOD_WINDOW_DURATION_TIME_UNIT")
    String http2RstFloodWindowDurationTimeUnit() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_IDLE_TIMEOUT_UNIT")
    String idleTimeoutUnit() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_INITIAL_SETTINGS")
    String initialSettings() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_KEY_CERT_OPTIONS")
    String keyCertOptions() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_LOG_ACTIVITY")
    String logActivity() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_MAX_FORM_BUFFERED_BYTES")
    String maxFormBufferedBytes() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_MAX_WEB_SOCKET_FRAME_SIZE")
    String maxWebSocketFrameSize() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_MAX_WEB_SOCKET_MESSAGE_SIZE")
    String maxWebSocketMessageSize() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_METRICS_NAME")
    String metricsName() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_PER_FRAME_WEB_SOCKET_COMPRESSION_SUPPORTED")
    String perFrameWebSocketCompressionSupported() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_PER_MESSAGE_WEB_SOCKET_COMPRESSION_SUPPORTED")
    String perMessageWebSocketCompressionSupported() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_PROXY_PROTOCOL_TIMEOUT")
    String proxyProtocolTimeout() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_PROXY_PROTOCOL_TIMEOUT_UNIT")
    String proxyProtocolTimeoutUnit() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_READ_IDLE_TIMEOUT")
    String readIdleTimeout() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_RECEIVE_BUFFER_SIZE")
    String receiveBufferSize() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_REGISTER_WEB_SOCKET_WRITE_HANDLERS")
    String registerWebSocketWriteHandlers() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_REGISTER_WRITE_HANDLER")
    String registerWriteHandler() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_REUSE_ADDRESS")
    String reuseAddress() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_REUSE_PORT")
    String reusePort() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_SEND_BUFFER_SIZE")
    String sendBufferSize() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_SNI")
    String sni() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_SO_LINGER")
    String soLinger() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_SSL")
    String ssl() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_SSL_ENGINE_OPTIONS")
    String sslEngineOptions() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_SSL_HANDSHAKE_TIMEOUT")
    String sslHandshakeTimeout() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_SSL_HANDSHAKE_TIMEOUT_UNIT")
    String sslHandshakeTimeoutUnit() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_STRICT_THREAD_MODE")
    String strictThreadMode() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TCP_CORK")
    String tcpCork() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TCP_FAST_OPEN")
    String tcpFastOpen() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TCP_NO_DELAY")
    String tcpNoDelay() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TCP_QUICK_ACK")
    String tcpQuickAck() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TCP_USER_TIMEOUT")
    String tcpUserTimeout() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TRACING_POLICY")
    String tracingPolicy() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TRAFFIC_CLASS")
    String trafficClass() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TRAFFIC_SHAPING_OPTIONS")
    String trafficShapingOptions() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_TRUST_OPTIONS")
    String trustOptions() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_USE_ALPN")
    String useAlpn() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_USE_PROXY_PROTOCOL")
    String useProxyProtocol() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_USE_SEMICOLON_AS_QUERY_PARAM_DELIMITER")
    String useSemicolonAsQueryParamDelimiter() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_WEB_SOCKET_ALLOW_SERVER_NO_CONTEXT")
    String webSocketAllowServerNoContext() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_WEB_SOCKET_CLOSING_TIMEOUT")
    String webSocketClosingTimeout() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_WEB_SOCKET_COMPRESSION_LEVEL")
    String webSocketCompressionLevel() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_WEB_SOCKET_PREFERRED_CLIENT_NO_CONTEXT")
    String webSocketPreferredClientNoContext() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_WEB_SOCKET_SUB_PROTOCOLS")
    String webSocketSubProtocols() default PropertyKey.INHERIT;

    @PropertyKey("HTTP_WRITE_IDLE_TIMEOUT")
    String writeIdleTimeout() default PropertyKey.INHERIT;
}
