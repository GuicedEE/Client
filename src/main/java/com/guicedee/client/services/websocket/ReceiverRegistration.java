package com.guicedee.client.services.websocket;

/** Lock for registering all message names from a receiver together. */
final class ReceiverRegistration {
    static final Object LOCK = new Object();

    private ReceiverRegistration() {}
}
