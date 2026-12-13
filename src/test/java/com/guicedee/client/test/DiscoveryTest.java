package com.guicedee.client.test;

import com.guicedee.client.services.IGuiceDiscovery;
import com.guicedee.client.utils.Discovery;
import org.junit.jupiter.api.Test;
import java.lang.annotation.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class DiscoveryTest {
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.PACKAGE})
    @Repeatable(Tags.class)
    public @interface Tag {
        String value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.PACKAGE})
    public @interface Tags {
        Tag[] value();
    }

    public interface Contract {}

    public abstract static class Parent implements Contract {}

    static boolean initialized;

    @Deprecated
    @Tag("one")
    @Tag("two")
    public static class Entry extends Parent {
        static {
            initialized = true;
        }

        @Deprecated
        private String field;

        @Deprecated
        private void method() {}
    }

    public static class Index implements IGuiceDiscovery<Index> {
        public Collection<Class<?>> classes() {
            return List.of(Entry.class, Entry.class, Parent.class);
        }

        public Collection<Package> packages() {
            return List.of(Entry.class.getPackage());
        }
    }

    @Test
    void spiQueriesPreservePrivateMetadataInheritanceAndRepeatableAnnotationsWithoutInitialization() {
        String previous = System.getProperty("GUICEDEE_DISCOVERY_MODE");
        try {
            System.setProperty("GUICEDEE_DISCOVERY_MODE", "spi");
            assertEquals(List.of(Entry.class, Parent.class), Discovery.registeredClasses());
            assertEquals(List.of(Entry.class), Discovery.annotatedClasses(Deprecated.class));
            assertEquals(List.of(Entry.class), Discovery.classesWithMethodAnnotation(Deprecated.class));
            assertEquals(List.of(Entry.class), Discovery.classesWithFieldAnnotation(Deprecated.class));
            assertEquals(List.of(Entry.class), Discovery.implementations(Contract.class));
            assertEquals(
                    List.of("one", "two", "package"),
                    Discovery.annotations(Tag.class).stream().map(Tag::value).toList());
            assertNull(Discovery.scanResult());
            assertFalse(initialized, "Discovery must not initialize application classes");
        } finally {
            restore(previous);
        }
    }

    @Test
    void processSingletonDiscoveryHonorsExactNamedModuleAndLeavesGeneralDiscoveryAlone() {
        String mode = System.getProperty("GUICEDEE_DISCOVERY_MODE");
        String requested = System.getProperty("GUICEDEE_PROCESS_CONFIG_MODULE");
        String entry = System.getProperty("jdk.module.main");
        Module owned = Entry.class.getModule();
        try {
            System.setProperty("GUICEDEE_DISCOVERY_MODE", "spi");
            System.clearProperty("GUICEDEE_PROCESS_CONFIG_MODULE");
            assertTrue(Discovery.processConfigurationModule().isEmpty());
            assertTrue(owned.isNamed(), "The discovery contract test uses a named boot module");
            assertThrows(
                    IllegalStateException.class,
                    () -> Discovery.selectProcessConfigurationModule(Object.class.getModule()),
                    "An unregistered module cannot become the process owner");
            assertTrue(Discovery.processConfigurationModule().isEmpty());
            System.setProperty("jdk.module.main", owned.getName());
            System.setProperty("GUICEDEE_PROCESS_CONFIG_MODULE", owned.getName());
            assertSame(owned, Discovery.processConfigurationModule().orElseThrow());
            assertTrue(Discovery.processAnnotation(Deprecated.class, owned).isPresent());
            assertTrue(Discovery.processAnnotation(Override.class, owned).isEmpty());
            assertThrows(IllegalStateException.class, () -> Discovery.processAnnotation(Tag.class, owned));
            assertTrue(Discovery.processAnnotation(Deprecated.class, Object.class.getModule())
                    .isEmpty());
            assertEquals(
                    List.of("one", "two", "package"),
                    Discovery.annotations(Tag.class).stream().map(Tag::value).toList());
            assertFalse(initialized);
            System.setProperty("GUICEDEE_PROCESS_CONFIG_MODULE", "java.base");
            assertThrows(IllegalStateException.class, Discovery::processConfigurationModule);
        } finally {
            restore(mode);
            restoreProperty("GUICEDEE_PROCESS_CONFIG_MODULE", requested);
            restoreProperty("jdk.module.main", entry);
        }
    }

    private static void restoreProperty(String name, String value) {
        if (value == null) System.clearProperty(name);
        else System.setProperty(name, value);
    }

    @Test
    void defaultPreservesScanningAndInvalidModeFailsClearly() {
        String previous = System.getProperty("GUICEDEE_DISCOVERY_MODE");
        try {
            System.clearProperty("GUICEDEE_DISCOVERY_MODE");
            assertEquals("scan", Discovery.mode());
            System.setProperty("GUICEDEE_DISCOVERY_MODE", "typo");
            assertThrows(IllegalArgumentException.class, Discovery::mode);
        } finally {
            restore(previous);
        }
    }

    @Test
    void embeddedClientAcceptsOnlyItsRegisteredLayer() throws Exception {
        var parent = ModuleLayer.boot();
        var name = Discovery.class.getModule().getName();
        var path = java.nio.file.Path.of(Discovery.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var graph = parent.configuration().resolve(
                java.lang.module.ModuleFinder.of(path), java.lang.module.ModuleFinder.of(), Set.of(name));
        var child = parent.defineModulesWithOneLoader(graph, ClassLoader.getPlatformClassLoader());
        var owner = child.findModule(name).orElseThrow();
        var loader = child.findLoader(name);
        var api = loader.loadClass("com.guicedee.client.IGuiceContext");
        var discovery = loader.loadClass(Discovery.class.getName());
        var select = discovery.getMethod("selectProcessConfigurationModule", Module.class);
        var entry = System.clearProperty("jdk.module.main");
        var configured = System.clearProperty("GUICEDEE_PROCESS_CONFIG_MODULE");
        try {
            api.getMethod("registerModule", String.class).invoke(null, name);
            assertThrows(java.lang.reflect.InvocationTargetException.class, () -> select.invoke(null, owner));
            api.getMethod("registerModule", Module.class).invoke(null, owner);
            assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> select.invoke(null, Discovery.class.getModule()));
            select.invoke(null, owner);
            assertEquals(Optional.of(owner), discovery.getMethod("processConfigurationModule").invoke(null));
        } finally {
            if (entry != null) System.setProperty("jdk.module.main", entry);
            if (configured != null) System.setProperty("GUICEDEE_PROCESS_CONFIG_MODULE", configured);
        }
    }

    private static void restore(String value) {
        if (value == null) System.clearProperty("GUICEDEE_DISCOVERY_MODE");
        else System.setProperty("GUICEDEE_DISCOVERY_MODE", value);
    }
}
