package com.guicedee.client.services.config;

import com.guicedee.client.services.IDefaultService;

import java.util.Set;

/**
 * Supplies JAR name patterns or exact file URIs of JARs and class directories to scan.
 *
 * @deprecated Use {@link IGuiceScanModuleInclusions} to select discovery sources.
 * @param <J> the implementing inclusions type
 */
@Deprecated
@FunctionalInterface
public interface IGuiceScanJarInclusions<J extends IGuiceScanJarInclusions<J>> extends IDefaultService<J> {
    /**
     * Returns the name patterns or file URIs to include in scanning.
     *
     * @return the included jar names
     */
    Set<String> includeJars();
}
