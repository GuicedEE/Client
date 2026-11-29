package com.guicedee.client.services;

import java.util.Collection;
import java.util.List;

/**
 * Explicit application discovery metadata. Register with module-info provides and
 * META-INF/services. Providers must be inexpensive and must not bootstrap injection.
 * Class literals register metadata without constructing application instances.
 */
public interface IGuiceDiscovery<J extends IGuiceDiscovery<J>> extends IDefaultService<J> {
    /** Classes containing annotations, handlers or other discovery metadata. */
    default Collection<Class<?>> classes() {
        return List.of();
    }
    /** Packages containing package-info annotations; class packages are also included. */
    default Collection<Package> packages() {
        return List.of();
    }
}
