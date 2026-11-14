package com.guicedee.client.test;

import com.guicedee.client.services.IGuiceDiscovery;
import com.guicedee.client.utils.Discovery;
import org.junit.jupiter.api.Test;
import java.lang.annotation.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class DiscoveryTest {
    @Retention(RetentionPolicy.RUNTIME) @Target({ElementType.TYPE, ElementType.PACKAGE})
    @Repeatable(Tags.class) public @interface Tag { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @Target({ElementType.TYPE, ElementType.PACKAGE})
    public @interface Tags { Tag[] value(); }
    public interface Contract {}
    public abstract static class Parent implements Contract {}
    static boolean initialized;
    @Deprecated @Tag("one") @Tag("two") public static class Entry extends Parent {
        static { initialized = true; }
        @Deprecated private String field;
        @Deprecated private void method() {}
    }
    public static class Index implements IGuiceDiscovery<Index> {
        public Collection<Class<?>> classes() { return List.of(Entry.class, Entry.class, Parent.class); }
        public Collection<Package> packages() { return List.of(Entry.class.getPackage()); }
    }
    @Test void spiQueriesPreservePrivateMetadataInheritanceAndRepeatableAnnotationsWithoutInitialization() {
        String previous = System.getProperty("GUICEDEE_DISCOVERY_MODE");
        try {
            System.setProperty("GUICEDEE_DISCOVERY_MODE", "spi");
            assertEquals(List.of(Entry.class, Parent.class), Discovery.registeredClasses());
            assertEquals(List.of(Entry.class), Discovery.annotatedClasses(Deprecated.class));
            assertEquals(List.of(Entry.class), Discovery.classesWithMethodAnnotation(Deprecated.class));
            assertEquals(List.of(Entry.class), Discovery.classesWithFieldAnnotation(Deprecated.class));
            assertEquals(List.of(Entry.class), Discovery.implementations(Contract.class));
            assertEquals(List.of("one", "two", "package"), Discovery.annotations(Tag.class).stream().map(Tag::value).toList());
            assertNull(Discovery.scanResult());
            assertFalse(initialized, "Discovery must not initialize application classes");
        } finally { restore(previous); }
    }
    @Test void defaultPreservesScanningAndInvalidModeFailsClearly() {
        String previous = System.getProperty("GUICEDEE_DISCOVERY_MODE");
        try {
            System.clearProperty("GUICEDEE_DISCOVERY_MODE");
            assertEquals("scan", Discovery.mode());
            System.setProperty("GUICEDEE_DISCOVERY_MODE", "typo");
            assertThrows(IllegalArgumentException.class, Discovery::mode);
        } finally { restore(previous); }
    }
    private static void restore(String value) {
        if (value == null) System.clearProperty("GUICEDEE_DISCOVERY_MODE");
        else System.setProperty("GUICEDEE_DISCOVERY_MODE", value);
    }
}
