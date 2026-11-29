package com.guicedee.client;

import com.guicedee.client.annotations.EnvironmentProperty;
import com.guicedee.client.annotations.GuiceOptions;
import lombok.extern.log4j.Log4j2;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Convenience helpers for resolving environment variables and system properties.
 * <p>
 * Resolution order (highest priority wins):
 * <ol>
 *     <li>System properties ({@code -Dkey=value})</li>
 *     <li>OS environment variables</li>
 *     <li>{@code .env.local} file (local overrides, typically git-ignored)</li>
 *     <li>{@code .env} file (shared defaults, may be committed)</li>
 *     <li>Registered application annotation defaults</li>
 *     <li>Provided default value</li>
 * </ol>
 */
@Log4j2
public class Environment {

    /** Parsed entries from {@code .env} file. */
    private static volatile Map<String, String> dotEnvEntries = Collections.emptyMap();
    /** Parsed entries from {@code .env.local} file (overrides .env). */
    private static volatile Map<String, String> dotEnvLocalEntries = Collections.emptyMap();
    /** Whether dot-env files have been loaded. */
    private static final AtomicBoolean dotEnvLoaded = new AtomicBoolean(false);
    /** Application annotation defaults, registered before any bootstrap settings are read. */
    private static volatile Map<String, String> applicationDefaults = Collections.emptyMap();

    /**
     * Registers bootstrap and application-specific annotation defaults without resolving or
     * promoting them to system properties. Call before creating the Guice context.
     * Class declarations override package declarations; external configuration takes precedence.
     */
    public static void configureApplication(Class<?> applicationClass) {
        Objects.requireNonNull(applicationClass, "applicationClass");
        Map<String, String> defaults = new LinkedHashMap<>();
        collectApplicationDefaults(applicationClass.getPackage(), defaults);
        collectApplicationDefaults(applicationClass, defaults);
        applicationDefaults = Map.copyOf(defaults);
    }

    private static void collectApplicationDefaults(
            java.lang.reflect.AnnotatedElement element, Map<String, String> defaults) {
        GuiceOptions options = element.getDeclaredAnnotation(GuiceOptions.class);
        if (options != null) {
            defaults.put(
                    "GUICEDEE_DISCOVERY_MODE", options.discoveryMode().name().toLowerCase(Locale.ROOT));
            defaults.put("GUICEDEE_LOG_LEVEL", options.logLevel());
        }
        for (EnvironmentProperty property : element.getDeclaredAnnotationsByType(EnvironmentProperty.class)) {
            if (property.name().isBlank()) {
                throw new IllegalArgumentException("EnvironmentProperty name must not be blank");
            }
            defaults.put(property.name(), property.value());
        }
    }

    /**
     * Utility class — not instantiable.
     */
    private Environment() {}

    /**
     * Resolves a property from system properties, environment variables, {@code .env.local}/{@code .env}
     * files, application annotation defaults, or the provided default.
     * <p>
     * This is a thin alias over {@link #getSystemPropertyOrEnvironment(String, String)} so that legacy
     * callers automatically benefit from dot-env file resolution. The resolution order is:
     * <ol>
     *     <li>System property ({@code -Dkey=value})</li>
     *     <li>OS environment variable (exact, then {@code UPPER_SNAKE} variant)</li>
     *     <li>{@code .env.local} then {@code .env}</li>
     *     <li>Application annotation default or caller default, with placeholders or bare names resolved</li>
     * </ol>
     * Lookups never promote defaults or file values to system properties. Each caller's
     * fallback remains independent, and external overrides retain their source priority.
     *
     * @param key          the system property or environment variable name
     * @param defaultValue the value to use when no source is set
     * @return the resolved value from system properties, environment variables, dot-env files, or the default
     */
    public static String getProperty(String key, String defaultValue) {
        return getSystemPropertyOrEnvironment(key, defaultValue);
    }

    /**
     * Returns an environment or system defined property with a default value.
     * <p>
     * System defined properties (-Dxxx=xxx) override environment variables.
     * If the named option is absent, the fallback can be a bare configuration name or
     * contain explicit placeholders. Missing bare names remain literal. Explicit
     * external option values are never interpreted as bare references.
     *
     * @param name         the name of the variable
     * @param defaultValue the default value to always return
     * @return the required value from the environment or system properties
     */
    public static String getSystemPropertyOrEnvironment(String name, String defaultValue) {
        String value = getConfiguredValue(name);
        return value != null ? value : resolveAnnotationValue(defaultValue != null ? defaultValue : "");
    }

    /**
     * Finds an explicitly configured value, returning {@code null} only when absent.
     * Useful when the caller already has a resolved fallback which must remain a value.
     * Empty configured values are retained; application annotation defaults are resolved.
     */
    public static String getSystemPropertyOrEnvironment(String name) {
        return getConfiguredValue(name);
    }

    /**
     * Resolves the first configured key, checking every source for each key in order.
     * Used for scoped settings (for example per-event before global). Empty values are
     * explicit values; an absent key advances to the next key. No defaults are cached.
     */
    public static String getSystemPropertyOrEnvironment(java.util.List<String> names, String defaultValue) {
        for (String name : names) {
            String value = getConfiguredValue(name);
            if (value != null) return value;
        }
        return resolveAnnotationValue(defaultValue != null ? defaultValue : "");
    }

    /**
     * Resolves an array-valued annotation fallback entry by entry before joining it.
     * A configured primary key wins as a complete value, including an empty string.
     */
    public static String getSystemPropertyOrEnvironment(String name, String delimiter, String... defaultValues) {
        return getSystemPropertyOrEnvironment(java.util.List.of(name), delimiter, defaultValues);
    }

    /** Resolves scoped array overrides before resolving individual annotation entries. */
    public static String getSystemPropertyOrEnvironment(
            java.util.List<String> names, String delimiter, String... defaultValues) {
        for (String name : names) {
            String value = getConfiguredValue(name);
            if (value != null) return value;
        }
        return java.util.Arrays.stream(defaultValues)
                .map(Environment::resolveAnnotationValue)
                .collect(java.util.stream.Collectors.joining(delimiter));
    }

    /**
     * Resolves annotation text containing either explicit placeholders or a bare property name.
     * For bare text, looks up the whole value using the normal source order; if absent, keeps
     * the literal. The referenced value may contain placeholders, but is not repeatedly
     * interpreted as another bare key. Explicit placeholder results also remain values.
     * Use the named lookup methods when an option has its own override key: that key wins.
     */
    public static String resolveAnnotationValue(String value) {
        if (value == null || value.isBlank() || value.contains("${")) return resolvePlaceholders(value);
        String referenced = getRawSystemPropertyOrEnvironment(value);
        return resolvePlaceholders(referenced != null ? referenced : value);
    }

    /** Distinguishes explicit configuration from annotation defaults, including empty values. */
    private static String getConfiguredValue(String name) {
        String value = getExternalSystemPropertyOrEnvironment(name);
        if (value != null) return resolvePlaceholders(value);
        String annotated = getDotEnvValue(name, applicationDefaults);
        return annotated != null ? resolveAnnotationValue(annotated) : null;
    }

    /**
     * Resolves placeholders in the form of ${env.VAR:-default} or ${VAR:-default} or ${VAR}.
     *
     * @param value The value containing placeholders.
     * @return The resolved value.
     */
    public static String resolvePlaceholders(String value) {
        if (value == null || !value.contains("${")) {
            return value;
        }

        String previous;
        String current = value;
        int iterations = 0;
        do {
            previous = current;
            current = resolvePlaceholdersOnce(current);
            iterations++;
        } while (!current.equals(previous) && iterations < 10); // Limit recursion to 10 levels

        return current;
    }

    private static String resolvePlaceholdersOnce(String value) {
        if (value == null || !value.contains("${")) {
            return value;
        }

        StringBuilder result = new StringBuilder();
        int lastPos = 0;
        int start = value.indexOf("${");

        while (start != -1) {
            result.append(value, lastPos, start);
            int end = findMatchingEnd(value, start);
            if (end == -1) {
                break;
            }

            String placeholder = value.substring(start + 2, end);
            String defaultValue = null;

            int defaultIdx = placeholder.indexOf(":-");
            int separatorLength = 2;
            if (defaultIdx == -1) {
                defaultIdx = placeholder.indexOf(":");
                separatorLength = 1;
            }
            if (defaultIdx != -1) {
                defaultValue = placeholder.substring(defaultIdx + separatorLength);
                placeholder = placeholder.substring(0, defaultIdx);
            }

            if (placeholder.startsWith("env.")) {
                placeholder = placeholder.substring(4);
            }

            String resolvedValue = getRawSystemPropertyOrEnvironment(placeholder);
            if (resolvedValue == null || resolvedValue.isEmpty()) {
                resolvedValue = defaultValue != null ? defaultValue : "${" + placeholder + "}";
            }

            result.append(resolvedValue);
            lastPos = end + 1;
            start = value.indexOf("${", lastPos);
        }

        result.append(value.substring(lastPos));
        return result.toString();
    }

    private static int findMatchingEnd(String value, int start) {
        int depth = 0;
        for (int i = start; i < value.length(); i++) {
            if (value.startsWith("${", i)) {
                depth++;
                i++; // skip {
            } else if (value.charAt(i) == '}') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static String getRawSystemPropertyOrEnvironment(String name) {
        String value = getExternalSystemPropertyOrEnvironment(name);
        return value != null ? value : getDotEnvValue(name, applicationDefaults);
    }

    private static String getExternalSystemPropertyOrEnvironment(String name) {
        ensureDotEnvLoaded();

        if (System.getProperty(name) != null) {
            return System.getProperty(name);
        }
        if (System.getenv(name) != null) {
            return System.getenv(name);
        }
        String envName = name.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
        if (System.getenv(envName) != null) {
            return System.getenv(envName);
        }
        // Check .env.local then .env
        String localValue = getDotEnvValue(name, dotEnvLocalEntries);
        if (localValue != null) {
            return localValue;
        }
        return getDotEnvValue(name, dotEnvEntries);
    }

    // ─── Dot-env file support ────────────────────────────────────────────────────

    /**
     * Looks up a property name in a dot-env map, trying exact match first,
     * then the uppercase/underscored variant.
     */
    private static String getDotEnvValue(String name, Map<String, String> entries) {
        if (entries.isEmpty()) {
            return null;
        }
        String value = entries.get(name);
        if (value != null) {
            return value;
        }
        // Try uppercase/underscored variant
        String envName = name.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
        return entries.get(envName);
    }

    /**
     * Lazily loads {@code .env} and {@code .env.local} files from the working directory.
     * Also checks the classpath root for dot-env files (supports IDE runs where user.dir
     * may differ from the module directory).
     * Thread-safe — files are loaded at most once.
     */
    private static synchronized void ensureDotEnvLoaded() {
        if (dotEnvLoaded.get()) return;
        Path cwd = Path.of(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        Map<String, String> shared = loadNearestDotEnv(cwd, ".env");
        Map<String, String> local = loadNearestDotEnv(cwd, ".env.local");
        dotEnvEntries = shared;
        dotEnvLocalEntries = local;
        // Publish only after both maps are available; concurrent lookups cannot see partial state.
        dotEnvLoaded.set(true);
        if (!shared.isEmpty() || !local.isEmpty()) {
            log.info(
                    "Loaded dot-env files: .env={} entries, .env.local={} entries (cwd: {})",
                    shared.size(),
                    local.size(),
                    cwd);
        }
    }

    private static Map<String, String> loadNearestDotEnv(Path cwd, String filename) {
        Path directory = cwd;
        for (int depth = 0; directory != null && depth <= 5; depth++, directory = directory.getParent()) {
            Path file = directory.resolve(filename);
            // An explicitly empty file is still the nearest file. Do not import a parent's values.
            if (Files.isRegularFile(file)) return loadDotEnvFile(file);
        }
        try {
            var resource = Environment.class.getClassLoader().getResource(filename);
            if (resource != null && "file".equals(resource.getProtocol())) {
                return loadDotEnvFile(Path.of(resource.toURI()));
            }
        } catch (Exception failure) {
            log.debug("Cannot load classpath dot-env file {}", filename, failure);
        }
        return Collections.emptyMap();
    }

    /**
     * Parses a dot-env file into a map.
     * Supports:
     * <ul>
     *     <li>Comments ({@code #})</li>
     *     <li>Empty lines</li>
     *     <li>{@code KEY=VALUE} and {@code KEY="VALUE"} and {@code KEY='VALUE'}</li>
     *     <li>{@code export KEY=VALUE} prefix</li>
     *     <li>Inline comments after unquoted values</li>
     * </ul>
     */
    private static Map<String, String> loadDotEnvFile(Path path) {
        if (!Files.isRegularFile(path)) {
            return Collections.emptyMap();
        }
        Map<String, String> entries = new LinkedHashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                // Strip optional 'export ' prefix
                if (line.startsWith("export ")) {
                    line = line.substring(7).trim();
                }
                int eqIdx = line.indexOf('=');
                if (eqIdx <= 0) {
                    continue;
                }
                String key = line.substring(0, eqIdx).trim();
                String value = line.substring(eqIdx + 1).trim();

                // Unquote if wrapped in matching quotes
                if (value.length() >= 2) {
                    char first = value.charAt(0);
                    char last = value.charAt(value.length() - 1);
                    if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                        value = value.substring(1, value.length() - 1);
                    } else {
                        // Strip inline comments for unquoted values
                        int commentIdx = value.indexOf(" #");
                        if (commentIdx > 0) {
                            value = value.substring(0, commentIdx).trim();
                        }
                    }
                }
                entries.put(key, value);
            }
            log.debug("📄 Parsed {} entries from {}", entries.size(), path.getFileName());
        } catch (IOException e) {
            log.debug("⚠️ Could not read dot-env file '{}': {}", path, e.getMessage());
        }
        return Collections.unmodifiableMap(entries);
    }

    /**
     * Forces a reload of dot-env files. Useful after changing the working directory or in tests.
     */
    public static synchronized void reloadDotEnv() {
        dotEnvLoaded.set(false);
        dotEnvEntries = Collections.emptyMap();
        dotEnvLocalEntries = Collections.emptyMap();
        ensureDotEnvLoaded();
    }

    /**
     * Returns all entries loaded from the {@code .env} file (unmodifiable).
     */
    public static Map<String, String> getDotEnvEntries() {
        ensureDotEnvLoaded();
        return dotEnvEntries;
    }

    /**
     * Returns all entries loaded from the {@code .env.local} file (unmodifiable).
     */
    public static Map<String, String> getDotEnvLocalEntries() {
        ensureDotEnvLoaded();
        return dotEnvLocalEntries;
    }
}
