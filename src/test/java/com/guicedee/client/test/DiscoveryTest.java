package com.guicedee.client.test;

import com.guicedee.client.IGuiceContext;
import com.guicedee.client.services.IGuiceDiscovery;
import com.guicedee.client.utils.Discovery;
import io.github.classgraph.ClassGraph;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import java.lang.annotation.*;
import java.lang.reflect.Proxy;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@Isolated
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

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
    public @interface Marker {}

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

        public Entry(@Marker String ignored) {}

        @Deprecated
        private void method() {}
    }

    @Marker
    public static class ScannedEntry extends Parent {
        @Marker
        private String field;

        @Marker
        private void method(@Marker String ignored) {}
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
            assertEquals(List.of(Entry.class), Discovery.classesWithParameterAnnotation(Marker.class));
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
    void spiRegistrationExposesOrderedAnnotationsAndRejectsMultipleSingletons() {
        String mode = System.getProperty("GUICEDEE_DISCOVERY_MODE");
        try {
            System.setProperty("GUICEDEE_DISCOVERY_MODE", " SPI ");
            assertEquals(List.of(Entry.class.getPackage()), Discovery.registeredPackages());
            assertEquals(List.of("one", "two", "package"),
                    Discovery.registeredAnnotations(Tag.class).stream().map(Tag::value).toList());
            assertEquals("one", Discovery.firstRegisteredAnnotation(Tag.class).orElseThrow().value());
            assertTrue(Discovery.firstRegisteredAnnotation(Marker.class).isEmpty());
            assertTrue(Discovery.hasRegisteredAnnotation(Deprecated.class.getName()));
            assertFalse(Discovery.hasRegisteredAnnotation(Marker.class.getName()));
            assertTrue(Discovery.singleAnnotation(Deprecated.class).isPresent());
            assertTrue(Discovery.singleAnnotation(Marker.class).isEmpty());
            var failure = assertThrows(IllegalStateException.class, () -> Discovery.singleAnnotation(Tag.class));
            assertEquals("Only one Tag configuration may be defined", failure.getMessage());
            assertFalse(Discovery.isConcrete(Contract.class));
        } finally {
            restore(mode);
        }
    }

    @Test
    void scanModeCombinesRegisteredAndScannedMetadata() {
        String mode = System.getProperty("GUICEDEE_DISCOVERY_MODE");
        String julManager = System.getProperty("java.util.logging.manager");
        String vertxLogger = System.getProperty("vertx.logger-delegate-factory-class-name");
        IGuiceContext previous = IGuiceContext.contexts.get("default");
        try (var scan = new ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .enableFieldInfo()
                .enableMethodInfo()
                .ignoreFieldVisibility()
                .ignoreMethodVisibility()
                .enableNonSystemModules()
                .enableModuleLayers(getClass().getModule().getLayer())
                .acceptModules(getClass().getModule().getName())
                .acceptPackages(getClass().getPackageName())
                .scan(2)) {
            IGuiceContext context = (IGuiceContext) Proxy.newProxyInstance(
                    IGuiceContext.class.getClassLoader(), new Class<?>[] {IGuiceContext.class}, (proxy, method, args) -> {
                        if (method.getName().equals("getScanResult")) return scan;
                        throw new UnsupportedOperationException(method.getName());
                    });
            IGuiceContext.contexts.put("default", context);
            System.setProperty("GUICEDEE_DISCOVERY_MODE", "scan");

            assertSame(scan, Discovery.scanResult());
            assertEquals(List.of(Entry.class), Discovery.annotatedClasses(Deprecated.class));
            assertEquals(List.of(ScannedEntry.class), Discovery.annotatedClasses(Marker.class));
            assertEquals(List.of(ScannedEntry.class), Discovery.classesWithFieldAnnotation(Marker.class));
            assertEquals(List.of(ScannedEntry.class), Discovery.classesWithMethodAnnotation(Marker.class));
            assertEquals(List.of(Entry.class, ScannedEntry.class), Discovery.classesWithParameterAnnotation(Marker.class));
            assertEquals(List.of(Entry.class, ScannedEntry.class), Discovery.implementations(Contract.class));
            assertEquals(List.of("one", "two", "package"),
                    Discovery.annotations(Tag.class).stream().map(Tag::value).toList());
            assertTrue(Discovery.processAnnotation(Marker.class, getClass().getModule()).isPresent());
            assertTrue(Discovery.processAnnotation(Marker.class, Object.class.getModule()).isEmpty());
            assertFalse(initialized);
        } finally {
            if (previous == null) IGuiceContext.contexts.remove("default");
            else IGuiceContext.contexts.put("default", previous);
            restore(mode);
            restoreProperty("java.util.logging.manager", julManager);
            restoreProperty("vertx.logger-delegate-factory-class-name", vertxLogger);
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
            System.setProperty("GUICEDEE_PROCESS_CONFIG_MODULE", " ");
            assertThrows(IllegalStateException.class, Discovery::processConfigurationModule);
            System.setProperty("jdk.module.main", "guicedee.client.coverage.unresolved");
            System.setProperty("GUICEDEE_PROCESS_CONFIG_MODULE", "guicedee.client.coverage.unresolved");
            var failure = assertThrows(IllegalStateException.class, Discovery::processConfigurationModule);
            assertEquals("Process configuration module is not resolved", failure.getMessage());
            assertThrows(IllegalArgumentException.class,
                    () -> Discovery.processAnnotation(Tag.class, ClassLoader.getSystemClassLoader().getUnnamedModule()));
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
            System.setProperty("GUICEDEE_PROCESS_CONFIG_MODULE", "java.base");
            var conflict = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> select.invoke(null, owner));
            assertEquals("Process configuration module selection conflicts with the entry module or setting",
                    conflict.getCause().getMessage());
            System.clearProperty("GUICEDEE_PROCESS_CONFIG_MODULE");
            select.invoke(null, owner);
            select.invoke(null, owner);
            var alreadySelected = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> select.invoke(null, Discovery.class.getModule()));
            assertEquals("Process configuration module is already selected", alreadySelected.getCause().getMessage());
            assertEquals(Optional.of(owner), discovery.getMethod("processConfigurationModule").invoke(null));
        } finally {
            restoreProperty("jdk.module.main", entry);
            restoreProperty("GUICEDEE_PROCESS_CONFIG_MODULE", configured);
        }
    }

    private static void restore(String value) {
        if (value == null) System.clearProperty("GUICEDEE_DISCOVERY_MODE");
        else System.setProperty("GUICEDEE_DISCOVERY_MODE", value);
    }
}
