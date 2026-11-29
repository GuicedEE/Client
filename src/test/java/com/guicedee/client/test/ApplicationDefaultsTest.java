package com.guicedee.client.test;

import com.guicedee.client.Environment;
import com.guicedee.client.annotations.EnvironmentProperty;
import com.guicedee.client.annotations.GuiceOptions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationDefaultsTest {
    @TempDir
    Path directory;

    private final Map<String, String> previous = new HashMap<>();

    @GuiceOptions(discoveryMode = GuiceOptions.DiscoveryMode.SPI, logLevel = "WARN")
    @EnvironmentProperty(name = "ANNOTATION_TEST_HOST", value = "localhost")
    @EnvironmentProperty(name = "ANNOTATION_TEST_URL", value = "http://${ANNOTATION_TEST_HOST}:8080")
    @EnvironmentProperty(name = "PATH", value = "annotation-path")
    static class Application {}

    @EnvironmentProperty(name = " ", value = "invalid")
    static class Invalid {}

    static class Unconfigured {}

    @BeforeEach
    void prepare() throws Exception {
        for (String key : new String[] {
            "user.dir",
            "GUICEDEE_DISCOVERY_MODE",
            "GUICEDEE_LOG_LEVEL",
            "ANNOTATION_TEST_HOST",
            "ANNOTATION_TEST_URL",
            "annotation.test.host",
            "PATH"
        }) {
            previous.put(key, System.getProperty(key));
            System.clearProperty(key);
        }
        System.setProperty("user.dir", directory.toString());
        // Avoid falling back to unrelated ancestor/classpath dot-env files.
        Files.writeString(directory.resolve(".env"), "UNRELATED_TEST_KEY=shared\n");
        Files.writeString(directory.resolve(".env.local"), "UNRELATED_TEST_KEY=local\n");
        Environment.reloadDotEnv();
        Environment.configureApplication(Application.class);
    }

    @AfterEach
    void restore() {
        Environment.configureApplication(Unconfigured.class);
        previous.forEach((key, value) -> {
            if (value == null) System.clearProperty(key);
            else System.setProperty(key, value);
        });
        Environment.reloadDotEnv();
    }

    @Test
    void defaultsAreAvailableBeforeDiscoveryWithoutEagerPropertyWrites() {
        assertNull(System.getProperty("GUICEDEE_DISCOVERY_MODE"));
        assertEquals("spi", Environment.getSystemPropertyOrEnvironment("GUICEDEE_DISCOVERY_MODE", "scan"));
        assertEquals("WARN", Environment.getSystemPropertyOrEnvironment("GUICEDEE_LOG_LEVEL", "INFO"));
        assertEquals("localhost", Environment.getSystemPropertyOrEnvironment("annotation.test.host", "fallback"));
    }

    @Test
    void placeholdersCanReferToAnAnnotationDefaultBeforeItHasBeenRead() {
        assertEquals("http://localhost:8080", Environment.getSystemPropertyOrEnvironment("ANNOTATION_TEST_URL", null));
    }

    @Test
    void systemPropertiesOverrideAnnotations() {
        System.setProperty("GUICEDEE_DISCOVERY_MODE", "scan");
        System.setProperty("ANNOTATION_TEST_HOST", "override");
        assertEquals("scan", Environment.getSystemPropertyOrEnvironment("GUICEDEE_DISCOVERY_MODE", "spi"));
        assertEquals("http://override:8080", Environment.getSystemPropertyOrEnvironment("ANNOTATION_TEST_URL", null));
    }

    @Test
    void processEnvironmentOverridesAnnotations() {
        String path = System.getenv("PATH");
        org.junit.jupiter.api.Assumptions.assumeTrue(path != null);
        assertEquals(path, Environment.getSystemPropertyOrEnvironment("PATH", "fallback"));
    }

    @Test
    void sharedDotEnvOverridesAnnotations() throws Exception {
        Files.writeString(directory.resolve(".env"), "ANNOTATION_TEST_HOST=shared\n");
        Environment.reloadDotEnv();
        assertEquals("shared", Environment.getSystemPropertyOrEnvironment("ANNOTATION_TEST_HOST", "fallback"));
    }

    @Test
    void localDotEnvOverridesSharedFileAndAnnotations() throws Exception {
        Files.writeString(directory.resolve(".env"), "ANNOTATION_TEST_HOST=shared\n");
        Files.writeString(directory.resolve(".env.local"), "ANNOTATION_TEST_HOST=local\n");
        Environment.reloadDotEnv();
        assertEquals("local", Environment.getSystemPropertyOrEnvironment("ANNOTATION_TEST_HOST", "fallback"));
    }

    @Test
    void invalidDeclarationDoesNotReplaceRegisteredDefaults() {
        assertThrows(IllegalArgumentException.class, () -> Environment.configureApplication(Invalid.class));
        assertEquals("localhost", Environment.getSystemPropertyOrEnvironment("ANNOTATION_TEST_HOST", "fallback"));
    }
}
