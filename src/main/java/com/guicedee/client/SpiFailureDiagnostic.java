package com.guicedee.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.regex.Pattern;

/** Optional, narrowly filtered diagnostics before an SPI exception is formatted by a logger. */
final class SpiFailureDiagnostic {
    private static final String PROPERTY = "guicedee.spi.failureDiagnostic";
    private static final String ENVIRONMENT = "GUICEDEE_SPI_FAILURE_DIAGNOSTIC";
    private static final int MAX_CAUSES = 4;
    private static final int MAX_FRAMES = 12;
    private static final int MAX_LABEL_LENGTH = 200;
    private static final Pattern CLASS = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*(?:\\.[A-Za-z_$][A-Za-z0-9_$]*)++");
    private static final Pattern METHOD = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*|<init>|<clinit>");

    private SpiFailureDiagnostic() {}

    static void emit(String loaderIdentity, ServiceLoader.Provider<?> provider, Throwable failure) {
        try {
            String setting = Environment.getSystemPropertyOrEnvironment(java.util.List.of(PROPERTY, ENVIRONMENT), "");
            Filter filter = filter(setting);
            if (filter == null || !("java.util.ServiceLoader[" + filter.spi + "]").equals(loaderIdentity)) return;
            String actual = provider.type().getName();
            if (!filter.provider.equals(actual)) return;
            String diagnostic = format(filter, actual, failure);
            if (diagnostic != null) System.err.println(diagnostic);
        } catch (RuntimeException | LinkageError | ServiceConfigurationError ignored) {
            // This optional diagnostic must not affect discovery or the original failure handling.
        }
    }

    private static Filter filter(String setting) {
        if (setting == null || setting.isEmpty() || setting.length() > 2048) return null;
        String[] sections = setting.split(";", -1);
        if (sections.length > 2) return null;
        String[] pair = sections[0].split("/", -1);
        if (pair.length != 2 || !classLabel(pair[0]) || !classLabel(pair[1])) return null;
        Set<String> origins = new LinkedHashSet<>();
        if (sections.length == 2) {
            String[] labels = sections[1].split(",", -1);
            if (labels.length > 12) return null;
            for (String label : labels) {
                String[] parts = label.split("#", -1);
                if (parts.length != 2
                        || !classLabel(parts[0])
                        || parts[1].length() > 64
                        || !METHOD.matcher(parts[1]).matches()
                        || !origins.add(label)) return null;
            }
        }
        return new Filter(pair[0], pair[1], origins);
    }

    private static String format(Filter filter, String provider, Throwable failure) {
        var causes = new ArrayList<String>(MAX_CAUSES);
        var origins = new LinkedHashSet<String>();
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable current = failure;
        while (current != null) {
            if (!seen.add(current)) return null;
            String type = current.getClass().getName();
            causes.add(classLabel(type) ? type : "other");
            if (!filter.origins.isEmpty()) {
                collectOrigin(current.getStackTrace(), filter.origins, origins);
            }
            if (causes.size() == MAX_CAUSES) break;
            current = current.getCause();
        }
        if (causes.isEmpty()) return null;
        return "guicedee-spi-provider-failure spi=" + filter.spi + " provider=" + provider
                + " causeTypes=" + String.join(",", causes)
                + " origins=" + (origins.isEmpty() ? "none" : String.join(",", origins));
    }

    private static void collectOrigin(StackTraceElement[] stack, Set<String> allowed, Set<String> origins) {
        for (int i = 0; i < Math.min(MAX_FRAMES, stack.length); i++) {
            String label = stack[i].getClassName() + "#" + stack[i].getMethodName();
            if (allowed.contains(label)) {
                origins.add(label);
                return;
            }
        }
    }

    private static boolean classLabel(String value) {
        return value.length() <= MAX_LABEL_LENGTH && CLASS.matcher(value).matches();
    }

    private record Filter(String spi, String provider, Set<String> origins) {}
}
