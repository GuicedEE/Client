package com.guicedee.client.test;

import com.guicedee.client.utils.LogUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.ConsoleAppender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import static org.junit.jupiter.api.Assertions.*;

@Isolated
class LogUtilsTest {
    private static final String PLAIN = "ConsoleStdOut";
    private static final String HIGHLIGHTED = "ConsoleStdOutHighlight";

    @Test
    void usesExplicitPatternsAndFallsBackWhenTheOverrideIsEmpty() {
        String pattern = System.setProperty("LOG_PATTERN", "%m%n");
        String highlight = System.setProperty("LOG_PATTERN_HIGHLIGHT", "%highlight{%m}%n");
        try {
            assertEquals("%m%n", LogUtils.getPattern());
            assertEquals("%highlight{%m}%n", LogUtils.getHighlightPattern());

            System.setProperty("LOG_PATTERN", "");
            System.setProperty("LOG_PATTERN_HIGHLIGHT", "");
            assertEquals(LogUtils.DEFAULT_PATTERN, LogUtils.getPattern());
            assertEquals(LogUtils.DEFAULT_HIGHLIGHT_PATTERN, LogUtils.getHighlightPattern());
        } finally {
            restoreProperty("LOG_PATTERN", pattern);
            restoreProperty("LOG_PATTERN_HIGHLIGHT", highlight);
        }
    }

    @Test
    void handsOffStandaloneConsolesOnlyToAnAttachedManagedPair() {
        var context = (LoggerContext) LogManager.getContext(false);
        var configuration = context.getConfiguration();
        var root = configuration.getRootLogger();
        var stdout = ConsoleAppender.newBuilder().setName("TestManagedStdout")
                .setTarget(ConsoleAppender.Target.SYSTEM_OUT).build();
        var stderr = ConsoleAppender.newBuilder().setName("TestManagedStderr")
                .setTarget(ConsoleAppender.Target.SYSTEM_ERR).build();
        try {
            LogUtils.addConsoleLogger(null);
            LogUtils.addHighlightedConsoleLogger(Level.INFO);
            var plain = configuration.getAppender(PLAIN);
            var highlighted = configuration.getAppender(HIGHLIGHTED);
            assertNotNull(plain);
            assertNotNull(highlighted);
            assertSame(plain, root.getAppenders().get(PLAIN));
            assertSame(highlighted, root.getAppenders().get(HIGHLIGHTED));
            LogUtils.addConsoleLogger(Level.WARN);
            assertSame(plain, configuration.getAppender(PLAIN));

            LogUtils.registerManagedConsole(configuration, stderr, stdout);
            assertTrue(plain.isStarted());
            LogUtils.registerManagedConsole(configuration, stdout, stderr);
            assertSame(plain, configuration.getAppender(PLAIN));

            stdout.start();
            stderr.start();
            configuration.addAppender(stdout);
            configuration.addAppender(stderr);
            root.addAppender(stdout, Level.INFO, null);
            LogUtils.registerManagedConsole(configuration, stdout, stderr);
            assertSame(highlighted, configuration.getAppender(HIGHLIGHTED));

            root.addAppender(stderr, Level.ERROR, null);
            LogUtils.registerManagedConsole(configuration, stdout, stderr);
            assertFalse(plain.isStarted());
            assertFalse(highlighted.isStarted());
            assertNull(root.getAppenders().get(PLAIN));
            assertNull(root.getAppenders().get(HIGHLIGHTED));

            LogUtils.addConsoleLogger();
            LogUtils.addHighlightedConsoleLogger();
            assertNull(configuration.getAppender(PLAIN));
            assertNull(configuration.getAppender(HIGHLIGHTED));
            assertSame(stdout, root.getAppenders().get(stdout.getName()));
            assertSame(stderr, root.getAppenders().get(stderr.getName()));
        } finally {
            for (String name : new String[] {PLAIN, HIGHLIGHTED, stdout.getName(), stderr.getName()}) {
                root.removeAppender(name);
                var appender = configuration.getAppenders().remove(name);
                if (appender != null) appender.stop();
            }
            context.updateLoggers();
        }
    }

    private static void restoreProperty(String key, String value) {
        if (value == null) System.clearProperty(key);
        else System.setProperty(key, value);
    }
}
