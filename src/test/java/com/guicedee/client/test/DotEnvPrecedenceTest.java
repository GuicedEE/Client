package com.guicedee.client.test;

import com.guicedee.client.Environment;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class DotEnvPrecedenceTest {
    private static final String KEY = "CONFIG_CONTRACT_DOTENV_VALUE";

    @TempDir
    Path directory;

    Properties original;
    Path child;

    @BeforeEach
    void isolate() throws Exception {
        original = (Properties) System.getProperties().clone();
        System.clearProperty(KEY);
        child = Files.createDirectory(directory.resolve("child"));
        System.setProperty("user.dir", child.toString());
        Files.writeString(child.resolve(".env"), "");
        Files.writeString(child.resolve(".env.local"), "");
        Environment.reloadDotEnv();
    }

    @AfterEach
    void restore() {
        System.setProperties(original);
        Environment.reloadDotEnv();
    }

    @Test
    void emptyNearestFilesDoNotImportParentConfiguration() throws Exception {
        Files.writeString(directory.resolve(".env"), KEY + "=parent\n");
        Files.writeString(directory.resolve(".env.local"), KEY + "=parent-local\n");
        Environment.reloadDotEnv();
        assertEquals("fallback", Environment.getProperty(KEY, "fallback"));
    }

    @Test
    void localFileHasPriorityEvenWhenFoundInParentDirectory() throws Exception {
        Files.delete(child.resolve(".env.local"));
        Files.writeString(directory.resolve(".env.local"), KEY + "=parent-local\n");
        Files.writeString(child.resolve(".env"), KEY + "=child-shared\n");
        Environment.reloadDotEnv();
        assertEquals("parent-local", Environment.getProperty(KEY, "fallback"));
    }

    @Test
    void reloadAndLaterSystemOverridesDoNotCompeteWithCachedDefaults() throws Exception {
        assertEquals("first", Environment.getProperty(KEY, "first"));
        Files.writeString(child.resolve(".env"), KEY + "=shared\n");
        Environment.reloadDotEnv();
        assertEquals("shared", Environment.getProperty(KEY, "second"));
        Files.writeString(child.resolve(".env.local"), KEY + "=${CONFIG_CONTRACT_MISSING:-local}\n");
        Environment.reloadDotEnv();
        assertEquals("local", Environment.getProperty(KEY, "second"));
        assertNull(System.getProperty(KEY));
        System.setProperty(KEY, "explicit");
        assertEquals("explicit", Environment.getProperty(KEY, "second"));
    }

    @Test
    void lookupKeepsItsSnapshotWhileAnotherThreadReloads() throws Exception {
        Files.writeString(child.resolve(".env"), KEY + "=shared\n");
        Files.writeString(child.resolve(".env.local"), KEY + "=before\n");
        Environment.reloadDotEnv();
        Files.writeString(child.resolve(".env.local"), KEY + "=after\n");

        CountDownLatch lookupStarted = new CountDownLatch(1);
        CountDownLatch reloadStarted = new CountDownLatch(1);
        CountDownLatch resumeLookup = new CountDownLatch(1);
        CountDownLatch resumeReload = new CountDownLatch(1);
        Properties gated = new Properties() {
            @Override
            public String getProperty(String name) {
                if (KEY.equals(name) && lookupStarted.getCount() > 0) {
                    lookupStarted.countDown();
                    await(resumeLookup);
                }
                return super.getProperty(name);
            }

            @Override
            public String getProperty(String name, String fallback) {
                if ("user.dir".equals(name) && reloadStarted.getCount() > 0) {
                    reloadStarted.countDown();
                    await(resumeReload);
                }
                return super.getProperty(name, fallback);
            }
        };
        gated.putAll(System.getProperties());
        System.setProperties(gated);
        try (var executor = Executors.newFixedThreadPool(2)) {
            try {
                var lookup = executor.submit(() -> Environment.getSystemPropertyOrEnvironment(KEY));
                await(lookupStarted);
                var reload = executor.submit(Environment::reloadDotEnv);
                await(reloadStarted);

                resumeLookup.countDown();
                assertEquals("before", lookup.get(5, TimeUnit.SECONDS));
                resumeReload.countDown();
                reload.get(5, TimeUnit.SECONDS);
                assertEquals("after", Environment.getSystemPropertyOrEnvironment(KEY));
            } finally {
                resumeLookup.countDown();
                resumeReload.countDown();
            }
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(5, TimeUnit.SECONDS), "Concurrent environment operation did not reach its checkpoint");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            fail("Interrupted while waiting for the environment operation", interrupted);
        }
    }

    @Test
    void configuredEmptyScopedValueDoesNotFallThroughToGlobal() {
        System.setProperty(KEY, "");
        System.setProperty(KEY + "_GLOBAL", "global");
        assertEquals("", Environment.getSystemPropertyOrEnvironment(List.of(KEY, KEY + "_GLOBAL"), "fallback"));
    }

    @Test
    void parsesExportedAndNormalizedKeysAndIgnoresMalformedLines() throws Exception {
        Files.writeString(child.resolve(".env"), """
                # shared configuration

                export GUICEDEE_CLIENT_COVERAGE_CASE = parsed # trailing comment
                GUICEDEE_CLIENT_COVERAGE_QUOTED='keep # literal'
                GUICEDEE_CLIENT_COVERAGE_SINGLE=x
                GUICEDEE_CLIENT_COVERAGE_EMPTY=
                GUICEDEE_CLIENT_COVERAGE_MALFORMED
                =no key
                """);
        Environment.reloadDotEnv();

        var entries = Environment.getDotEnvEntries();
        assertEquals(Map.of(
                "GUICEDEE_CLIENT_COVERAGE_CASE", "parsed",
                "GUICEDEE_CLIENT_COVERAGE_QUOTED", "keep # literal",
                "GUICEDEE_CLIENT_COVERAGE_SINGLE", "x",
                "GUICEDEE_CLIENT_COVERAGE_EMPTY", ""), entries);
        assertEquals("parsed", Environment.getSystemPropertyOrEnvironment("guicedee.client.coverage-case"));
        assertThrows(UnsupportedOperationException.class, () -> entries.put("extra", "value"));
    }

    @Test
    void unreadableLocalFileLeavesSharedConfigurationAvailable() throws Exception {
        Files.writeString(child.resolve(".env"), KEY + "=shared\n");
        Files.write(child.resolve(".env.local"), new byte[] {(byte) 0xC3, 0x28});
        Environment.reloadDotEnv();

        assertTrue(Environment.getDotEnvLocalEntries().isEmpty());
        assertEquals("shared", Environment.getSystemPropertyOrEnvironment(KEY));
    }

    @Test
    void includesTheFifthParentButDoesNotSearchTheSixth() throws Exception {
        Path deep = Files.createDirectories(child.resolve("one/two/three/four/five"));
        Files.writeString(child.resolve(".env"), KEY + "=five\n");
        Files.writeString(directory.resolve(".env"), KEY + "=six\n");
        Files.writeString(deep.resolve(".env.local"), "");
        System.setProperty("user.dir", deep.toString());

        Environment.reloadDotEnv();
        assertEquals("five", Environment.getSystemPropertyOrEnvironment(KEY));

        Files.delete(child.resolve(".env"));
        Environment.reloadDotEnv();
        assertEquals("fallback", Environment.getSystemPropertyOrEnvironment(KEY, "fallback"));
    }
}
