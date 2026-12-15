package com.guicedee.client.utils;

import com.guicedee.client.Environment;
import com.guicedee.client.IGuiceContext;
import com.guicedee.client.services.IDefaultService;
import com.guicedee.client.services.IGuiceDiscovery;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.PackageInfo;
import io.github.classgraph.ScanResult;
import java.lang.annotation.Annotation;
import java.lang.annotation.Repeatable;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Predicate;

/** SPI-first discovery with an optional ClassGraph convenience fallback. */
public final class Discovery {
    private Discovery() {}

    private static final String PACKAGE_INFO_SUFFIX = ".package-info";
    private static final AtomicReference<Registration> REGISTRATION = new AtomicReference<>(new Registration());

    /** Scanning remains the compatibility default; applications opt into complete SPI registration. */
    public static String mode() {
        String mode = Environment.getSystemPropertyOrEnvironment("GUICEDEE_DISCOVERY_MODE", "scan")
                .trim()
                .toLowerCase(Locale.ROOT);
        if (!mode.equals("spi") && !mode.equals("scan"))
            throw new IllegalArgumentException("GUICEDEE_DISCOVERY_MODE must be spi or scan");
        return mode;
    }

    public static boolean isSpiOnly() {
        return mode().equals("spi");
    }
    /** For adapters still using raw metadata; null explicitly means SPI-only. */
    public static ScanResult scanResult() {
        return isSpiOnly() ? null : IGuiceContext.instance().getScanResult();
    }

    private record Registered(List<Class<?>> classes, List<Package> packages) {}

    private static final class Registration {
        private Registered entries;

        synchronized Registered entries() {
            if (entries == null) entries = load();
            return entries;
        }

        private Registered load() {
            var providers = ServiceLoader.load(IGuiceDiscovery.class).stream()
                    .map(ServiceLoader.Provider::get)
                    .sorted(Comparator.<IGuiceDiscovery>comparingInt(IDefaultService::sortOrder)
                            .thenComparing(p -> p.getClass().getName()))
                    .toList();
            Set<Class<?>> classes = new LinkedHashSet<>();
            Set<Package> packages = new LinkedHashSet<>();
            for (IGuiceDiscovery<?> provider : providers) {
                classes.addAll(Objects.requireNonNull(provider.classes(), "discovery classes"));
                packages.addAll(Objects.requireNonNull(provider.packages(), "discovery packages"));
            }
            classes.forEach(type -> packages.add(type.getPackage()));
            return new Registered(List.copyOf(classes), List.copyOf(packages));
        }
    }

    /** Discards the discovery index when the Guice lifecycle ends. */
    public static void clearRegistration() {
        REGISTRATION.set(new Registration());
    }

    public static List<Class<?>> registeredClasses() {
        return REGISTRATION.get().entries().classes();
    }

    public static List<Package> registeredPackages() {
        return REGISTRATION.get().entries().packages();
    }

    private static List<Class<?>> classes(Predicate<Class<?>> match, Function<ScanResult, ClassInfoList> scanQuery) {
        Set<Class<?>> result = new LinkedHashSet<>();
        registeredClasses().stream().filter(match).forEach(result::add);
        if (!isSpiOnly())
            for (var info : scanQuery.apply(IGuiceContext.instance().getScanResult()))
                result.add(ClassLoading.loadClass(info));
        return List.copyOf(result);
    }

    public static List<Class<?>> annotatedClasses(Class<? extends Annotation> annotation) {
        return classes(type -> type.isAnnotationPresent(annotation), scan -> scan.getClassesWithAnnotation(annotation));
    }

    public static List<Class<?>> classesWithMethodAnnotation(Class<? extends Annotation> annotation) {
        return classes(
                type -> Arrays.stream(type.getDeclaredMethods())
                        .anyMatch(method -> method.isAnnotationPresent(annotation)),
                scan -> scan.getClassesWithMethodAnnotation(annotation));
    }

    public static List<Class<?>> classesWithFieldAnnotation(Class<? extends Annotation> annotation) {
        return classes(
                type -> Arrays.stream(type.getDeclaredFields())
                        .anyMatch(field -> field.isAnnotationPresent(annotation)),
                scan -> scan.getAllClasses().filter(info -> info.hasDeclaredFieldAnnotation(annotation)));
    }

    public static List<Class<?>> classesWithParameterAnnotation(Class<? extends Annotation> annotation) {
        return classes(type -> java.util.stream.Stream.concat(Arrays.stream(type.getDeclaredConstructors()),
                        Arrays.stream(type.getDeclaredMethods()))
                .flatMap(executable -> Arrays.stream(executable.getParameters()))
                .anyMatch(parameter -> parameter.isAnnotationPresent(annotation)),
                scan -> scan.getClassesWithMethodParameterAnnotation(annotation));
    }

    public static List<Class<?>> implementations(Class<?> service) {
        return classes(
                        type -> service.isAssignableFrom(type) && type != service,
                        scan -> scan.getAllClassesImplementing(service))
                .stream()
                .filter(Discovery::isConcrete)
                .toList();
    }

    public static boolean isConcrete(Class<?> type) {
        return !type.isInterface() && !Modifier.isAbstract(type.getModifiers());
    }

    /** Explicit metadata only, including repeatable annotations and directly registered packages. */
    public static <A extends Annotation> List<A> registeredAnnotations(Class<A> annotation) {
        List<A> result = new ArrayList<>();
        for (var type : registeredClasses()) result.addAll(Arrays.asList(type.getAnnotationsByType(annotation)));
        for (var pkg : registeredPackages()) result.addAll(Arrays.asList(pkg.getDeclaredAnnotationsByType(annotation)));
        return List.copyOf(result);
    }

    public static <A extends Annotation> Optional<A> firstRegisteredAnnotation(Class<A> annotation) {
        return registeredAnnotations(annotation).stream().findFirst();
    }
    /** Includes repeatable class/package annotations, deduplicated by their declaring element. */
    public static <A extends Annotation> List<A> annotations(Class<A> annotation) {
        Set<AnnotatedElement> elements = new LinkedHashSet<>(registeredClasses());
        elements.addAll(registeredPackages());
        if (!isSpiOnly()) {
            var scan = IGuiceContext.instance().getScanResult();
            Repeatable repeatable = annotation.getAnnotation(Repeatable.class);
            // ClassGraph stores package annotations separately from annotated classes.
            for (var pkg : scan.getPackageInfo()) {
                if (hasPackageAnnotation(pkg, annotation, repeatable)) {
                    elements.add(loadAnnotatedPackage(scan, pkg));
                }
            }
            for (var info : annotatedClassInfo(scan, annotation, repeatable)) {
                elements.add(declaringElement(ClassLoading.loadClass(info)));
            }
        }
        List<A> result = new ArrayList<>();
        for (var element : elements) result.addAll(Arrays.asList(element.getAnnotationsByType(annotation)));
        return List.copyOf(result);
    }

    private static Set<ClassInfo> annotatedClassInfo(
            ScanResult scan, Class<? extends Annotation> annotation, Repeatable repeatable) {
        Set<ClassInfo> infos = new LinkedHashSet<>(scan.getClassesWithAnnotation(annotation));
        if (repeatable != null) infos.addAll(scan.getClassesWithAnnotation(repeatable.value()));
        return infos;
    }

    private static boolean hasPackageAnnotation(
            PackageInfo pkg, Class<? extends Annotation> annotation, Repeatable repeatable) {
        return pkg.getDirectAnnotationInfo(annotation.getName()) != null
                || (repeatable != null && pkg.getDirectAnnotationInfo(repeatable.value().getName()) != null);
    }

    private static Package loadAnnotatedPackage(ScanResult scan, PackageInfo pkg) {
        String infoName = pkg.getName() + PACKAGE_INFO_SUFFIX;
        var info = scan.getClassInfo(infoName);
        if (info != null) return ClassLoading.loadClass(info).getPackage();
        var classes = pkg.getClassInfo();
        if (!classes.isEmpty()) return ClassLoading.loadClass(classes.getFirst()).getPackage();
        try {
            return Class.forName(infoName, false, Thread.currentThread().getContextClassLoader()).getPackage();
        } catch (ClassNotFoundException failure) {
            throw new IllegalArgumentException("Cannot load annotated package " + pkg.getName(), failure);
        }
    }

    private static AnnotatedElement declaringElement(Class<?> type) {
        // The JVM represents package annotations on a synthetic package-info interface.
        return type.getName().endsWith(PACKAGE_INFO_SUFFIX) ? type.getPackage() : type;
    }
    /** A global configuration has one declaring class or package, in either discovery mode. */
    public static <A extends Annotation> Optional<A> singleAnnotation(Class<A> annotation) {
        var values = annotations(annotation);
        if (values.size() > 1)
            throw new IllegalStateException("Only one " + annotation.getSimpleName() + " configuration may be defined");
        return values.stream().findFirst();
    }

    private static final AtomicReference<Module> SELECTED_PROCESS_CONFIGURATION_MODULE = new AtomicReference<>();

    /**
     * Trusted bootstrap only, after registering exactly one actual application root.
     * Useful for JVM source/embedded launchers without a named JDK entry module.
     */
    public static synchronized void selectProcessConfigurationModule(Module owner) {
        Objects.requireNonNull(owner, "process configuration module");
        var selected = SELECTED_PROCESS_CONFIGURATION_MODULE.get();
        if (selected != null && selected != owner)
            throw new IllegalStateException("Process configuration module is already selected");
        requireRegisteredProcessRoot(owner);
        SELECTED_PROCESS_CONFIGURATION_MODULE.set(owner);
    }

    private static void requireRegisteredProcessRoot(Module owner) {
        if (!owner.isNamed()
                || owner.getLayer() == null || owner.getLayer() != Discovery.class.getModule().getLayer()
                || !Set.copyOf(IGuiceContext.registerModuleForScanning).equals(Set.of(owner.getName())))
            throw new IllegalStateException(
                    "Process configuration requires one explicitly registered module in the client layer");
        if (owner.getLayer() != ModuleLayer.boot() && !IGuiceContext.scanModules.contains(owner))
            throw new IllegalStateException("Embedded process configuration requires an explicit module identity");
        String entry = System.getProperty("jdk.module.main");
        String configured = Environment.getSystemPropertyOrEnvironment("GUICEDEE_PROCESS_CONFIG_MODULE");
        if ((entry != null && !owner.getName().equals(entry))
                || (configured != null && !owner.getName().equals(configured)))
            throw new IllegalStateException(
                    "Process configuration module selection conflicts with the entry module or setting");
    }

    /** Explicit named Java executable configuration. Native/legacy launches are unchanged when unset. */
    public static Optional<Module> processConfigurationModule() {
        var selected = SELECTED_PROCESS_CONFIGURATION_MODULE.get();
        if (selected != null) {
            requireRegisteredProcessRoot(selected);
            return Optional.of(selected);
        }
        String name = Environment.getSystemPropertyOrEnvironment("GUICEDEE_PROCESS_CONFIG_MODULE");
        if (name == null) return Optional.empty();
        if (name.isBlank() || !name.equals(System.getProperty("jdk.module.main")))
            throw new IllegalStateException("Process configuration module must be the named JVM entry module");
        return Optional.of(ModuleLayer.boot()
                .findModule(name)
                .orElseThrow(() -> new IllegalStateException("Process configuration module is not resolved")));
    }

    /** Use only metadata declared by the exact boot-layer owner, not its dependency modules. */
    public static <A extends Annotation> Optional<A> processAnnotation(Class<A> annotation, Module owner) {
        Objects.requireNonNull(owner, "process configuration module");
        if (!owner.isNamed() || owner.getLayer() == null || owner.getLayer() != Discovery.class.getModule().getLayer())
            throw new IllegalArgumentException("Process configuration requires a named module in the client layer");
        Set<AnnotatedElement> elements = new LinkedHashSet<>();
        registeredClasses().stream().filter(type -> type.getModule() == owner).forEach(elements::add);
        // A Package has no module accessor. Resolve its package-info through the exact owner.
        registeredPackages().forEach(pkg -> addProcessPackage(elements, owner, pkg.getName()));
        if (!isSpiOnly()) {
            addScannedProcessElements(elements, annotation, owner);
        }
        List<A> values = new ArrayList<>();
        for (var element : elements) values.addAll(Arrays.asList(element.getDeclaredAnnotationsByType(annotation)));
        if (values.size() > 1)
            throw new IllegalStateException(
                    "Only one " + annotation.getSimpleName() + " configuration may be defined in the process module");
        return values.stream().findFirst();
    }

    private static void addScannedProcessElements(
            Set<AnnotatedElement> elements, Class<? extends Annotation> annotation, Module owner) {
        var scan = IGuiceContext.instance().getScanResult();
        Repeatable repeatable = annotation.getAnnotation(Repeatable.class);
        for (var info : annotatedClassInfo(scan, annotation, repeatable)) {
            if (info.getModuleInfo() == null || !owner.getName().equals(info.getModuleInfo().getName())) continue;
            Class<?> type = Class.forName(owner, info.getName());
            if (type != null) elements.add(declaringElement(type));
        }
        for (var pkg : scan.getPackageInfo()) {
            if (hasPackageAnnotation(pkg, annotation, repeatable)) addProcessPackage(elements, owner, pkg.getName());
        }
    }

    private static void addProcessPackage(Set<AnnotatedElement> elements, Module owner, String name) {
        if (!owner.getPackages().contains(name)) return;
        Class<?> info = Class.forName(owner, name + PACKAGE_INFO_SUFFIX);
        if (info != null) elements.add(info.getPackage());
    }

    public static boolean hasRegisteredAnnotation(String name) {
        return java.util.stream.Stream.concat(registeredClasses().stream(), registeredPackages().stream())
                .flatMap(element -> Arrays.stream(element.getAnnotations()))
                .anyMatch(annotation -> annotation.annotationType().getName().equals(name));
    }
}
