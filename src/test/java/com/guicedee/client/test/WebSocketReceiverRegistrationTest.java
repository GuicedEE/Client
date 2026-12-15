package com.guicedee.client.test;

import com.guicedee.client.services.websocket.IGuicedWebSocket;
import com.guicedee.client.services.websocket.IWebSocketMessageReceiver;
import com.guicedee.client.services.websocket.WebSocketMessageReceiver;
import io.smallrye.mutiny.Uni;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertSame;

class WebSocketReceiverRegistrationTest {
    @Test
    void registrationDoesNotWaitForAnUnrelatedStringMonitor() throws Exception {
        var receivers = IGuicedWebSocket.messageListeners;
        var receiver = new TestReceiver();
        String bootstrap = "registration-test-bootstrap";
        receivers.put(bootstrap, receiver);
        try (var executor = Executors.newSingleThreadExecutor()) {
            Object previousMonitor = "Websocket";
            synchronized (previousMonitor) {
                executor.submit(() -> IGuicedWebSocket.addWebSocketMessageReceiver(receiver))
                        .get(5, TimeUnit.SECONDS);
            }
            for (String name : receiver.messageNames()) {
                assertSame(receiver, receivers.get(name));
            }
        } finally {
            receivers.remove(bootstrap, receiver);
            for (String name : receiver.messageNames()) {
                receivers.remove(name, receiver);
            }
        }
    }

    private static final class TestReceiver implements IWebSocketMessageReceiver<Void, TestReceiver> {
        @Override
        public Set<String> messageNames() {
            return Set.of("registration-test-one", "registration-test-two");
        }

        @Override
        public Uni<Void> receiveMessage(WebSocketMessageReceiver<?> message) {
            return Uni.createFrom().voidItem();
        }
    }
}
