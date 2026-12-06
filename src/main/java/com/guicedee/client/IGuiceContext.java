package com.guicedee.client;

import com.guicedee.client.utils.ClassLoading;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.guicedee.client.annotations.INotEnhanceable;
import com.guicedee.client.annotations.INotInjectable;
import com.guicedee.client.services.IDefaultService;
import com.guicedee.client.services.IGuiceConfig;
import com.guicedee.client.services.IGuiceProvider;
import com.guicedee.client.services.lifecycle.IGuicePreDestroy;
import com.guicedee.client.services.lifecycle.IGuicePreStartup;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ScanResult;
import io.vertx.core.Future;
import lombok.Getter;
import org.apache.logging.log4j.LogManager;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central access point for the Guiced client injector, configuration, and lifecycle loading.
 * <p>
 * Provides static helpers for bootstrap, service loading, and scoped injection while exposing
 * instance-level hooks for lifecycle coordination.
 */
public interface IGuiceContext {
    /**
     * Registered Guice contexts keyed by name (typically "default").
     */
    Map<String, IGuiceContext> contexts = new HashMap<>();
    /**
     * Module names included in discovery.
     */
    Set<String> registerModuleForScanning = new LinkedHashSet<>();
    /** Application classes registered for module scanning. */
    Set<Class<?>> scanRoots = new LinkedHashSet<>();
    /** Keep the registered layer available across injectors for as long as its application owns it. */
    Set<java.lang.Module> scanModules = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    /**
     * Additional Guice modules to include during injector creation.
     */
    List<com.google.inject.Module> modules = new ArrayList<>();
    /**
     * Cache of loaded service types and their resolved implementations.
     */
    Map<Class<?>, Set<?>> allLoadedServices = new LinkedHashMap<>();

    /**
     * Returns the shared cache of loaded service types.
     *
     * @return the loaded service cache
     */
    static Map<Class<?>, Set<?>> getAllLoadedServices() {
        return allLoadedServices;
    }

    /**
     * Returns the default Guice context, initializing it via {@link ServiceLoader} if needed.
     * Best not to log before this to apply proper logging
     *
     * @return the default {@link IGuiceContext}
     */
    static IGuiceContext getContext() {
        System.setProperty("java.util.logging.manager", "org.apache.logging.log4j.jul.LogManager");
        System.setProperty(
                "vertx.logger-delegate-factory-class-name", "io.vertx.core.logging.Log4j2LogDelegateFactory");
        if (contexts.isEmpty()) {
            ServiceLoader<IGuiceProvider> load = ServiceLoader.load(IGuiceProvider.class);
            for (IGuiceProvider iGuiceProvider : load) {
                IGuiceContext iGuiceContext = iGuiceProvider.get();
                // todo make this allow multiples for tests or something
                contexts.put("default", iGuiceContext);
                break;
            }
        }
        var out = contexts.get("default");
        if (out == null) {
            try {
                Class<?> guiceContextClass = Class.forName("com.guicedee.guicedinjection.GuiceContext");
                Object instance = guiceContextClass.getMethod("instance").invoke(null);
                if (instance instanceof IGuiceContext ctx) {
                    contexts.put("default", ctx);
                    ctx.getConfig()
                            .setClasspathScanning(true)
                            .setAnnotationScanning(true)
                            .setMethodInfo(true)
                            .setFieldInfo(true);
                    out = ctx;
                }
            } catch (Exception e) {
                // Class.forName fallback failed
            }
            if (out == null) {
                throw new RuntimeException(
                        "No Guice Contexts have been registered. Please add guiced.net:inject to the dependencies");
            }
        }
        return out;
    }

    /**
     * Alias for {@link #getContext()}.
     *
     * @return the default {@link IGuiceContext}
     */
    static IGuiceContext instance() {
        return getContext();
    }

    /**
     * Returns a future completed when the injector loading process finishes.
     *
     * @return the loading completion future
     */
    Future<Void> getLoadingFinished();

    /**
     * Returns the Guice injector for this context.
     *
     * @return the injector
     */
    Injector inject();

    /** Injector used by member and instance lookups. Restarting a stopped context requires explicit injection. */
    default Injector injectorForLookup() {
        return inject();
    }

    /** Non-starting lookup for infrastructure that must not bootstrap the application. */
    default java.util.Optional<Injector> existingInjector() {
        return java.util.Optional.empty();
    }

    /**
     * Returns the Guice configuration backing this context.
     *
     * @return the configuration
     */
    IGuiceConfig<?> getConfig();

    /**
     * Shuts down the context and releases resources.
     */
    void destroy();

    /**
     * Resolves an instance from the injector, optionally constructing and member-injecting entities.
     *
     * @param type the Guice key to resolve
     * @param <T>  the resolved type
     * @return the resolved instance
     */
    static <T> T get(Key<T> type) {
        @SuppressWarnings("unchecked")
        Class<T> clazz = (Class<T>) type.getTypeLiteral().getRawType();
        T instance;
        boolean isEntityType = isEntityType(clazz);
        if (isNotEnhanceable(clazz) || isEntityType) {
            try {
                instance = clazz.getDeclaredConstructor().newInstance();
                if (!isNotInjectable(clazz)) {
                    getContext().injectorForLookup().injectMembers(instance);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            instance = getContext().injectorForLookup().getInstance(type);
        }
        return instance;
    }

    private static boolean isNotEnhanceable(Class<?> clazz) {
        return clazz.isAnnotationPresent(INotEnhanceable.class);
    }

    private static boolean isNotInjectable(Class<?> clazz) {
        return clazz.isAnnotationPresent(INotInjectable.class);
    }

    private static boolean isEntityType(Class<?> clazz) {
        try {
            for (Annotation annotation : clazz.getAnnotations()) {
                if (annotation.annotationType().getCanonicalName().equalsIgnoreCase("jakarta.persistence.Entity")) {
                    return true;
                }
            }
        } catch (NullPointerException npe) {
            return false;
        }
        return false;
    }

    /**
     * Resolves an instance from the injector using an optional binding annotation.
     *
     * @param type       the requested type
     * @param annotation the binding annotation, or {@code null} for the default binding
     * @param <T>        the resolved type
     * @return the resolved instance
     */
    static <T> T get(Class<T> type, Class<? extends Annotation> annotation) {
        if (annotation == null) {
            return get(Key.get(type));
        }
        return get(Key.get(type, annotation));
    }

    /**
     * Resolves an instance from the injector using the default binding.
     *
     * @param type the requested type
     * @param <T>  the resolved type
     * @return the resolved instance
     */
    static <T> T get(Class<T> type) {
        return get(type, null);
    }

    /**
     * Returns the classpath scan result associated with this context.
     *
     * @return the scan result
     */
    ScanResult getScanResult();

    /**
     * Cache of service loader type names to resolved implementation classes.
     */
    Map<String, Set<Class>> loaderClasses = new ConcurrentHashMap<>();

    /**
     * Loads service implementations into a sorted set, optionally scanning the classpath.
     *
     * @param loader the service loader to enumerate
     * @param <T>    the service type
     * @return a sorted set of injected service instances
     */
    static <T extends Comparable<T>> Set<T> loaderToSet(ServiceLoader<T> loader) {
        @SuppressWarnings("rawtypes")
        Set<Class> loadeds = new HashSet<>();

        String type = loader.toString();
        type = type.replace("java.util.ServiceLoader[", "");
        type = type.substring(0, type.length() - 1);
        if (!loaderClasses.containsKey(type)) {
            IGuiceConfig<?> config = getContext().getConfig();
            if (config.isServiceLoadWithClassPath() && !com.guicedee.client.utils.Discovery.isSpiOnly()) {
                for (ClassInfo classInfo : instance().getScanResult().getAllClassesImplementing(type)) {
                    Class<T> load = (Class<T>) ClassLoading.loadClass(classInfo);
                    loadeds.add(load);
                }
            }
            for (ServiceLoader.Provider<T> provider : loader.stream().toList()) {
                try {
                    T newInstance = provider.get();
                    loadeds.add(newInstance.getClass());
                } catch (NoClassDefFoundError e) {
                    LogManager.getLogger(IGuiceContext.class)
                            .debug(
                                    "❌ Provider not found to provide instance of '{}' to TreeSet: {}",
                                    type,
                                    e.getMessage(),
                                    e);
                } catch (Throwable T) {
                    LogManager.getLogger(IGuiceContext.class)
                            .error("❌ Failed to provide instance of '{}' to TreeSet: {}", type, T.getMessage(), T);
                }
            }
            loaderClasses.put(type, loadeds);
        }

        Set<T> outcomes = new TreeSet<>();
        for (Class<?> aClass : loaderClasses.get(type)) {
            try {
                //noinspection unchecked
                outcomes.add((T) IGuiceContext.get(aClass));
            } catch (Throwable t) {
                LogManager.getLogger(IGuiceContext.class)
                        .error("❌ Failed to provide instance of '{}' to TreeSet: {}", type, t.getMessage(), t);
            }
        }
        return outcomes;
    }

    /**
     * Loads service implementations without member injection.
     *
     * @param loader the service loader to enumerate
     * @param <T>    the service type
     * @return a set of instantiated services
     */
    static <T> Set<T> loaderToSetNoInjection(ServiceLoader<T> loader) {
        // Bootstrap services are registered providers. Starting ClassGraph here re-enters
        // configuration before its scan settings are applied. The old scan results were
        // never added to output; leave annotation discovery to the configured scan phase.
        String type = loader.toString();
        Set<T> output = new LinkedHashSet<>();
        // Use ServiceLoader.stream() to handle individual provider failures gracefully
        // so that a missing optional dependency (e.g. vertx-auth-oauth2) doesn't prevent
        // other providers from loading
        for (ServiceLoader.Provider<T> provider : loader.stream().toList()) {
            try {
                T newInstance = provider.get();
                output.add(newInstance);
            } catch (NoClassDefFoundError e) {
                LogManager.getLogger(IGuiceContext.class)
                        .debug("❌ Provider not found to provide instance of '{}' to Set: {}", type, e.getMessage(), e);
            } catch (Throwable T) {
                SpiFailureDiagnostic.emit(type, provider, T);
                LogManager.getLogger(IGuiceContext.class)
                        .error("❌ Cannot load services for '{}': {}", type, T.getMessage(), T);
            }
        }
        return output;
    }

    /**
     * Loads the implementation classes for a service loader without instantiating them.
     *
     * @param loader the service loader to enumerate
     * @param <T>    the service type
     * @return the set of implementation classes
     */
    static <T extends Comparable<T>> Set<Class<T>> loadClassSet(ServiceLoader<T> loader) {
        String type = loader.toString();
        type = type.replace("java.util.ServiceLoader[", "");
        type = type.substring(0, type.length() - 1);

        if (!loaderClasses.containsKey(type)) {
            Set<Class> loadeds = new HashSet<>();
            IGuiceConfig<?> config = getContext().getConfig();
            if (config.isServiceLoadWithClassPath() && !com.guicedee.client.utils.Discovery.isSpiOnly()) {
                for (ClassInfo classInfo : instance().getScanResult().getAllClassesImplementing(type)) {
                    @SuppressWarnings("unchecked")
                    Class<T> load = (Class<T>) ClassLoading.loadClass(classInfo);
                    loadeds.add(load);
                }
            } else {
            }

            for (ServiceLoader.Provider<T> provider : loader.stream().toList()) {
                try {
                    T newInstance = provider.get();
                    //noinspection unchecked
                    Class<T> implementationClass = (Class<T>) newInstance.getClass();
                    loadeds.add(implementationClass);
                } catch (Throwable T) {
                    LogManager.getLogger(IGuiceContext.class)
                            .error("❌ Failed to provide instance of '{}' to TreeSet: {}", type, T.getMessage(), T);
                }
            }

            loaderClasses.put(type, loadeds);
        }

        //noinspection unchecked
        Set<Class<T>> result = (Set) loaderClasses.get(type);
        return result;
    }

    /**
     * Loads services through the provided loader and injects them if required by the context.
     *
     * @param loaderType    the service type
     * @param serviceLoader the backing service loader
     * @param <T>           the service type
     * @return a set of loaded service instances
     */
    <T extends IDefaultService<T>> Set<T> getLoader(Class<T> loaderType, ServiceLoader<T> serviceLoader);

    /**
     * Loads services with optional injection suppression.
     *
     * @param loaderType    the service type
     * @param dontInject    when true, bypasses injector member injection
     * @param serviceLoader the backing service loader
     * @param <T>           the service type
     * @return a set of loaded service instances
     */
    <T extends IDefaultService<T>> Set<T> getLoader(
            Class<T> loaderType, @SuppressWarnings("unused") boolean dontInject, ServiceLoader<T> serviceLoader);

    /**
     * Indicates whether the injector is currently being built.
     *
     * @return true when injector creation is in progress
     */
    boolean isBuildingInjector();

    /**
     * Includes a resolved Java module in discovery.
     *
     * @param javaModuleName the module name from {@code module-info.java}
     */
    static void registerModule(String javaModuleName) {
        registerModuleForScanning.add(javaModuleName);
    }

    /**
     * Includes the named module and layer containing an application class.
     * Call before injection; a class literal does not initialize the application class.
     *
     * @param applicationClass a class in a named application module
     */
    static void registerModule(Class<?> applicationClass) {
        java.util.Objects.requireNonNull(applicationClass, "applicationClass");
        registerModule(applicationClass.getModule());
        scanRoots.add(applicationClass);
    }

    /** Includes a resolved module from its owning layer. */
    static void registerModule(java.lang.Module module) {
        if (module.getLayer() == null)
            throw new IllegalArgumentException("Scan root must belong to a named module in a layer: " + module);
        scanModules.add(module);
        registerModuleForScanning.add(module.getName());
    }

    /**
     * Adds a Guice module to the injector for processing.
     *
     * @param module the Guice module to register
     */
    static void registerModule(com.google.inject.Module module) {
        modules.add(module);
    }

    /**
     * Loads pre-destroy lifecycle services in call order.
     *
     * @return the pre-destroy service set
     */
    Set<IGuicePreDestroy> loadPreDestroyServices();

    /**
     * Loads pre-startup lifecycle services in call order.
     *
     * @return the pre-startup service set
     */
    Set<IGuicePreStartup> loadPreStartupServices();
}
