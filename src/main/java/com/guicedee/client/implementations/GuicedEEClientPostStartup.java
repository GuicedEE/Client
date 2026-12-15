package com.guicedee.client.implementations;

import com.guicedee.client.services.lifecycle.IGuicePostStartup;
import com.guicedee.client.services.websocket.IGuicedWebSocket;
import io.smallrye.mutiny.Uni;

import java.util.List;

/**
 * Post-startup hook that loads WebSocket receivers.
 * <p>
 * Purpose: initialize WebSocket listener registration after injector creation.
 * Trigger: executed during {@link com.guicedee.client.services.lifecycle.IGuicePostStartup#postLoad()}.
 * Order: {@link #sortOrder()} ensures it runs early in post-startup.
 * Idempotency: safe to call repeatedly; registration checks avoid duplicates.
 */
public class GuicedEEClientPostStartup implements IGuicePostStartup<GuicedEEClientPostStartup> {
    /**
     * Creates a new post-startup hook for WebSocket receiver loading.
     */
    public GuicedEEClientPostStartup() {
        // ServiceLoader creates this hook before the injector is ready.
    }

    /**
     * Loads and registers WebSocket message receivers.
     *
     * @return a completed future indicating success
     */
    @Override
    public List<Uni<Boolean>> postLoad() {
        IGuicedWebSocket.loadWebSocketReceivers();
        return List.of(Uni.createFrom().item(true));
    }

    /**
     * Ensures this hook runs near the beginning of post-startup.
     *
     * @return the sort order
     */
    @Override
    public Integer sortOrder() {
        return Integer.MIN_VALUE + 650;
    }
}
