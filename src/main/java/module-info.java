import com.guicedee.client.implementations.GuicedEEClientModule;
import com.guicedee.client.implementations.GuicedEEClientPostStartup;
import com.guicedee.client.implementations.GuicedEEClientStartup;
import com.guicedee.client.services.IGuiceProvider;
import com.guicedee.client.services.lifecycle.*;
import com.guicedee.client.services.websocket.IWebSocketMessageReceiver;
import com.guicedee.client.scopes.mutiny.CallScopeUniInterceptor;

/**
 * Guiced client module definition, exporting the client API, lifecycle hooks, scopes, and service contracts.
 */
module com.guicedee.client {
    requires transitive com.google.guice;
    requires transitive io.github.classgraph;
				
    exports com.guicedee.client;

    requires transitive io.vertx.core;
    requires transitive org.jspecify;
    requires static lombok;
    requires org.apache.commons.lang3;

    // slf4j config
    requires org.apache.logging.log4j.core;
    requires org.apache.logging.log4j.layout.template.json;
    requires org.apache.logging.log4j.jul;
    requires org.apache.logging.log4j;
    requires org.apache.logging.log4j.slf4j2.impl;
    requires java.logging;

    requires static jakarta.inject;
    requires io.smallrye.mutiny;

    uses IGuiceProvider;
    uses com.guicedee.client.services.IGuiceDiscovery;
    uses com.guicedee.client.services.IJsonCodec;
    uses IOnCallScopeEnter;
    uses IOnCallScopeExit;
    uses IWebSocketMessageReceiver;

    opens com.guicedee.client.implementations to
            com.google.guice;
    opens com.guicedee.client to
            tools.jackson.databind;

    exports com.guicedee.client.services;
    exports com.guicedee.client.implementations;
    exports com.guicedee.client.annotations;
    exports com.guicedee.client.utils;

    opens com.guicedee.client.utils to
            tools.jackson.databind;

    exports com.guicedee.client.scopes;
    exports com.guicedee.client.scopes.mutiny;

    opens com.guicedee.client.scopes to
            tools.jackson.databind;
    opens com.guicedee.client.services to
            com.google.guice;
    opens com.guicedee.client.annotations to
            com.google.guice;

    exports com.guicedee.client.services.websocket;

    opens com.guicedee.client.services.websocket to
            tools.jackson.databind,
            com.google.guice;

    exports com.guicedee.client.services.lifecycle;

    opens com.guicedee.client.services.lifecycle to
            com.google.guice;
    opens com.guicedee.client.services.config to
            com.google.guice;

    exports com.guicedee.client.services.config;

    provides IGuicePreStartup with
            GuicedEEClientStartup;
    provides IGuicePostStartup with
            GuicedEEClientPostStartup;
    provides IGuiceModule with
            GuicedEEClientModule;
    provides io.smallrye.mutiny.infrastructure.UniInterceptor with
            CallScopeUniInterceptor;
}
