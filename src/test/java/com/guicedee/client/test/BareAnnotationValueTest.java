package com.guicedee.client.test;

import com.guicedee.client.Environment;
import com.guicedee.client.annotations.EnvironmentProperty;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class BareAnnotationValueTest {
    private static final String OPTION = "ANNOTATION_BARE_OPTION";
    private static final String REFERENCE = "ANNOTATION_BARE_REFERENCE";

    @TempDir
    Path directory;

    private Properties original;

    @EnvironmentProperty(name = OPTION, value = REFERENCE)
    @EnvironmentProperty(name = REFERENCE, value = "application-default")
    static class Application {}

    static class Unconfigured {}

    @BeforeEach
    void isolate() throws Exception {
        original = (Properties) System.getProperties().clone();
        System.getProperties().keySet().removeIf(key -> key.toString().startsWith("ANNOTATION_BARE_"));
        System.setProperty("user.dir", directory.toString());
        Files.writeString(directory.resolve(".env"), "");
        Files.writeString(directory.resolve(".env.local"), "");
        Environment.configureApplication(Unconfigured.class);
        Environment.reloadDotEnv();
    }

    @AfterEach
    void restore() {
        System.setProperties(original);
        Environment.configureApplication(Unconfigured.class);
        Environment.reloadDotEnv();
    }

    @Test
    void bareNameUsesTheNormalSourceOrderWithoutCaching() throws Exception {
        assertEquals(REFERENCE, Environment.getProperty(OPTION, REFERENCE));
        Files.writeString(directory.resolve(".env"), REFERENCE + "=shared\n");
        Environment.reloadDotEnv();
        assertEquals("shared", Environment.getProperty(OPTION, REFERENCE));
        Files.writeString(directory.resolve(".env.local"), REFERENCE + "=local\n");
        Environment.reloadDotEnv();
        assertEquals("local", Environment.getProperty(OPTION, REFERENCE));
        System.setProperty(REFERENCE, "system");
        assertEquals("system", Environment.getProperty(OPTION, REFERENCE));
        assertNull(System.getProperty(OPTION));
    }

    @Test
    void processEnvironmentAndNormalizedNamesAreSupported() throws Exception {
        Assumptions.assumeTrue(System.getenv("PATH") != null);
        System.clearProperty("PATH");
        Files.writeString(directory.resolve(".env.local"), "PATH=file-value\n" + REFERENCE + "=normalized\n");
        Environment.reloadDotEnv();
        assertEquals(System.getenv("PATH"), Environment.getProperty(OPTION, "PATH"));
        assertEquals("normalized", Environment.getProperty(OPTION, "annotation.bare-reference"));
        System.setProperty("PATH", "system-path");
        assertEquals("system-path", Environment.getProperty(OPTION, "PATH"));
    }

    @Test
    void canonicalOptionWinsAcrossAllSourcesBeforeBareNameIsTried() throws Exception {
        Files.writeString(directory.resolve(".env"), OPTION + "=normal-value\n");
        Environment.reloadDotEnv();
        System.setProperty(REFERENCE, "referenced-system-value");
        assertEquals("normal-value", Environment.getProperty(OPTION, REFERENCE));
        System.setProperty(OPTION, REFERENCE);
        assertEquals(REFERENCE, Environment.getProperty(OPTION, "fallback"));
        System.setProperty(OPTION, "");
        assertEquals("", Environment.getProperty(OPTION, REFERENCE));
    }

    @Test
    void missingReferencesPreserveLiteralsAndEmptyReferencesStayEmpty() {
        assertEquals("https://example.test/path", Environment.resolveAnnotationValue("https://example.test/path"));
        assertEquals("literal-name", Environment.resolveAnnotationValue("literal-name"));
        assertNull(Environment.resolveAnnotationValue(null));
        assertEquals("", Environment.resolveAnnotationValue(""));
        assertEquals("  ", Environment.resolveAnnotationValue("  "));
        System.setProperty(REFERENCE, "");
        assertEquals("", Environment.getProperty(OPTION, REFERENCE));
    }

    @Test
    void referencedValuesExpandPlaceholdersButDoNotChainBareKeys() {
        System.setProperty(REFERENCE, "${ANNOTATION_BARE_NESTED:-expanded}");
        assertEquals("expanded", Environment.getProperty(OPTION, REFERENCE));
        System.setProperty(REFERENCE, "ANNOTATION_BARE_NESTED");
        System.setProperty("ANNOTATION_BARE_NESTED", "should-not-chain");
        assertEquals("ANNOTATION_BARE_NESTED", Environment.getProperty(OPTION, REFERENCE));
        assertEquals("ANNOTATION_BARE_NESTED", Environment.getProperty(OPTION, "${" + REFERENCE + "}"));
        System.setProperty(REFERENCE, REFERENCE);
        assertEquals(REFERENCE, Environment.getProperty(OPTION, REFERENCE));
    }

    @Test
    void explicitPlaceholderSyntaxAndFallbacksRemainSupported() {
        System.setProperty(REFERENCE, "resolved");
        assertEquals("resolved", Environment.getProperty(OPTION, "${" + REFERENCE + "}"));
        assertEquals("prefix-resolved", Environment.resolveAnnotationValue("prefix-${env." + REFERENCE + "}"));
        assertEquals("fallback", Environment.resolveAnnotationValue("${ANNOTATION_BARE_MISSING:fallback}"));
        assertEquals("fallback", Environment.resolveAnnotationValue("${ANNOTATION_BARE_MISSING:-fallback}"));
        assertEquals("${ANNOTATION_BARE_MISSING}", Environment.resolveAnnotationValue("${ANNOTATION_BARE_MISSING}"));
        // A placeholder's fallback is a value, not a second bare-name reference.
        assertEquals(REFERENCE, Environment.resolveAnnotationValue("${ANNOTATION_BARE_MISSING:-" + REFERENCE + "}"));
    }

    @Test
    void applicationDefaultsCanReferenceBareNamesBeforeAnyLookup() {
        Environment.configureApplication(Application.class);
        assertEquals("application-default", Environment.getProperty(OPTION, "fallback"));
        System.setProperty(REFERENCE, "external-default");
        assertEquals("external-default", Environment.getProperty(OPTION, "fallback"));
        System.setProperty(OPTION, "explicit-option");
        assertEquals("explicit-option", Environment.getProperty(OPTION, "fallback"));
    }

    @Test
    void scopedAndGlobalKeysAreBothCheckedBeforeTheAnnotation() throws Exception {
        System.setProperty(REFERENCE, "annotation-value");
        var keys = List.of(OPTION + "_SCOPED", OPTION);
        assertEquals("annotation-value", Environment.getSystemPropertyOrEnvironment(keys, REFERENCE));
        System.setProperty(OPTION, "global-value");
        assertEquals("global-value", Environment.getSystemPropertyOrEnvironment(keys, REFERENCE));
        Files.writeString(directory.resolve(".env"), OPTION + "_SCOPED=scoped-value\n");
        Environment.reloadDotEnv();
        assertEquals("scoped-value", Environment.getSystemPropertyOrEnvironment(keys, REFERENCE));
    }

    @Test
    void arrayDefaultsResolveEachEntryAndExplicitOverridesRemainValues() {
        System.setProperty(REFERENCE, "one,two");
        assertEquals("one,two,literal,three", Environment.getSystemPropertyOrEnvironment(OPTION, ",", new String[] {
            REFERENCE, "literal", "${ANNOTATION_BARE_MISSING:-three}"
        }));
        System.setProperty(OPTION, REFERENCE);
        assertEquals(REFERENCE, Environment.getSystemPropertyOrEnvironment(OPTION, ",", new String[] {REFERENCE}));
        System.setProperty(OPTION, "");
        assertEquals("", Environment.getSystemPropertyOrEnvironment(OPTION, ",", new String[] {REFERENCE}));
    }

    @Test
    void configuredLookupDistinguishesAbsentFromEmptyWithoutResolvingAnExternalBareName() {
        assertNull(Environment.getSystemPropertyOrEnvironment(OPTION));
        System.setProperty(REFERENCE, "referenced-value");
        System.setProperty(OPTION, REFERENCE);
        assertEquals(REFERENCE, Environment.getSystemPropertyOrEnvironment(OPTION));
        System.setProperty(OPTION, "");
        assertEquals("", Environment.getSystemPropertyOrEnvironment(OPTION));
    }

    @Test
    void scopedArrayOverridesPrecedeEntryResolution() throws Exception {
        System.setProperty(REFERENCE, "one");
        var names = List.of(OPTION + "_SCOPED", OPTION);
        assertEquals(
                "one,two", Environment.getSystemPropertyOrEnvironment(names, ",", new String[] {REFERENCE, "two"}));
        System.setProperty(OPTION, "global");
        Files.writeString(directory.resolve(".env"), OPTION + "_SCOPED=" + REFERENCE + "\n");
        Environment.reloadDotEnv();
        assertEquals(REFERENCE, Environment.getSystemPropertyOrEnvironment(names, ",", new String[] {REFERENCE}));
    }
}
