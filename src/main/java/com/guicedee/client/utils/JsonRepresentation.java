package com.guicedee.client.utils;

import com.guicedee.client.services.IJsonCodec;
import java.util.Comparator;
import java.util.Optional;
import java.util.ServiceLoader;

/** Lazy access to the optional representation SPI, without a dependency on a JSON implementation. */
public final class JsonRepresentation {
    private JsonRepresentation() {}

    private static final class Provider {
        static final Optional<IJsonCodec> INSTANCE = ServiceLoader.load(IJsonCodec.class).stream()
                .map(ServiceLoader.Provider::get)
                .min(Comparator.comparingInt(IJsonCodec::sortOrder)
                        .thenComparing(codec -> codec.getClass().getName()));
    }

    public static Optional<IJsonCodec> find() {
        return Provider.INSTANCE;
    }

    public static IJsonCodec require() {
        return find().orElseThrow(() -> new IllegalStateException("JSON representation is not installed; add "
                + "guiced.net.representations:json-representation or provide IJsonCodec via SPI"));
    }
}
