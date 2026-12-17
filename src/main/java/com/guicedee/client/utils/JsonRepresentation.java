package com.guicedee.client.utils;

import com.guicedee.client.services.IJsonCodec;
import java.util.Comparator;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.concurrent.atomic.AtomicReference;

/** Lazy access to the optional representation SPI, without a dependency on a JSON implementation. */
public final class JsonRepresentation {
    private JsonRepresentation() {}

    private static final AtomicReference<Provider> PROVIDER = new AtomicReference<>(new Provider());

    private static final class Provider {
        private Optional<IJsonCodec> instance = Optional.empty();
        private boolean loaded;

        synchronized Optional<IJsonCodec> find() {
            if (!loaded) {
                instance = ServiceLoader.load(IJsonCodec.class).stream()
                        .map(ServiceLoader.Provider::get)
                        .min(Comparator.comparingInt(IJsonCodec::sortOrder)
                                .thenComparing(codec -> codec.getClass().getName()));
                loaded = true;
            }
            return instance;
        }
    }

    /** Discards the selected codec when the Guice lifecycle ends. */
    public static void clearProvider() {
        PROVIDER.set(new Provider());
    }

    public static Optional<IJsonCodec> find() {
        return PROVIDER.get().find();
    }

    public static IJsonCodec require() {
        return find().orElseThrow(() -> new IllegalStateException("JSON representation is not installed; add "
                + "com.guicedee.representations:json-representation or provide IJsonCodec via SPI"));
    }
}
