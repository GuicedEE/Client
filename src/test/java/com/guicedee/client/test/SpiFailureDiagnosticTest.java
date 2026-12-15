package com.guicedee.client.test;

import com.guicedee.client.IGuiceContext;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.*;

public class SpiFailureDiagnosticTest {
    private static final String PROPERTY = "guicedee.spi.failureDiagnostic";
    private static final String PREFIX = "guicedee-spi-provider-failure ";
    private static final String SERVICE = TestService.class.getName();
    private static final String PROVIDER = FailedProvider.class.getName();
    private static final String ORIGIN = SpiFailureDiagnosticTest.class.getName() + "#ownedOrigin";

    @Test
    void emitsOnlyAllowlistedIdentityAndFourCauseTypesWithoutChangingProviderLoading() {
        List<String> markers = load(SERVICE + "/" + PROVIDER + ";" + ORIGIN);
        assertEquals(1, markers.size());
        String marker = markers.getFirst();
        assertEquals(
                PREFIX + "spi=" + SERVICE + " provider=" + PROVIDER
                        + " causeTypes=java.util.ServiceConfigurationError,java.lang.IllegalStateException,"
                        + "java.lang.IllegalArgumentException,java.lang.UnsupportedOperationException"
                        + " origins=" + ORIGIN,
                marker);
        assertFalse(marker.contains("private"));
        assertFalse(marker.contains("IOException"));
        assertFalse(marker.contains(OtherProvider.class.getName()));
    }

    @Test
    void defaultWrongPairAndMalformedOriginsDoNotEmit() {
        assertTrue(load(null).isEmpty());
        assertTrue(load("com.invalid.Spi/" + PROVIDER).isEmpty());
        assertTrue(load(SERVICE + "/com.invalid.Provider").isEmpty());
        assertTrue(load(SERVICE + "/" + PROVIDER + ";bad\nvalue").isEmpty());
    }

    @Test
    void emitsTypesWithoutOriginsWhenNoneAreAllowed() {
        List<String> markers = load(SERVICE + "/" + PROVIDER);
        assertEquals(1, markers.size());
        assertTrue(markers.getFirst().endsWith(" origins=none"));
    }

    @Test
    void validatesLongOriginNamesWithoutChangingProviderLoading() {
        String className = "a." + "b.".repeat(98) + "cd";
        String pair = SERVICE + "/" + PROVIDER + ";";
        assertEquals(1, load(pair + className + "#method").size());
        assertTrue(load(pair + className + "x#method").isEmpty());
        assertTrue(load(pair + "a." + "b.".repeat(98) + "#method").isEmpty());
    }

    @Test
    void unsafeThrowableTraversalFailsClosedAndDoesNotBlockHealthyProvider() {
        assertTrue(load(SERVICE + "/" + OtherProvider.class.getName()).isEmpty());
    }

    private static synchronized List<String> load(String selection) {
        String old = System.getProperty(PROPERTY);
        PrintStream previous = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream sink = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            if (selection == null) System.clearProperty(PROPERTY);
            else System.setProperty(PROPERTY, selection);
            System.setErr(sink);
            var selected = IGuiceContext.loaderToSetNoInjection(ServiceLoader.load(TestService.class));
            assertEquals(1, selected.size());
            assertInstanceOf(HealthyProvider.class, selected.iterator().next());
        } finally {
            System.setErr(previous);
            if (old == null) System.clearProperty(PROPERTY);
            else System.setProperty(PROPERTY, old);
        }
        return captured.toString(StandardCharsets.UTF_8)
                .lines()
                .filter(line -> line.startsWith(PREFIX))
                .toList();
    }

    public interface TestService {}

    public static final class FailedProvider implements TestService {
        public FailedProvider() {
            var fourth = new java.io.IOException("private-depth");
            var third = new UnsupportedOperationException("private-package-config", fourth);
            var second = new IllegalArgumentException("private credential", third);
            var first = new IllegalStateException("private raw failure", second);
            first.setStackTrace(new StackTraceElement[] {
                new StackTraceElement("com.unverified.Origin", "privateToken", "private/path", 10),
                new StackTraceElement(SpiFailureDiagnosticTest.class.getName(), "ownedOrigin", "private/path", 48)
            });
            throw first;
        }
    }

    public static final class OtherProvider implements TestService {
        public OtherProvider() {
            throw new UnsafeFailure();
        }
    }

    private static final class UnsafeFailure extends IllegalStateException {
        @Override
        public synchronized Throwable getCause() {
            if (StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                    .getCallerClass()
                    .getName()
                    .equals("com.guicedee.client.SpiFailureDiagnostic")) {
                throw new IllegalStateException("private failure while reading cause");
            }
            return super.getCause();
        }
    }

    public static final class HealthyProvider implements TestService {}
}
