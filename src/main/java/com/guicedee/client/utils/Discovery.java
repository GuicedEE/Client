package com.guicedee.client.utils;

import com.guicedee.client.Environment;
import com.guicedee.client.IGuiceContext;
import com.guicedee.client.services.IGuiceDiscovery;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import java.lang.annotation.Annotation;
import java.lang.annotation.Repeatable;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/** SPI-first discovery with an optional ClassGraph convenience fallback. */
public final class Discovery {
    private Discovery() {}

    /** Scanning remains the compatibility default; applications opt into complete SPI registration. */
    public static String mode() {
        String mode = Environment.getSystemPropertyOrEnvironment("GUICEDEE_DISCOVERY_MODE", "scan").trim().toLowerCase(Locale.ROOT);
        if (!mode.equals("spi") && !mode.equals("scan"))
            throw new IllegalArgumentException("GUICEDEE_DISCOVERY_MODE must be spi or scan");
        return mode;
    }
    public static boolean isSpiOnly() {
        return mode().equals("spi");
    }
    /** For adapters still using raw metadata; null explicitly means SPI-only. */
    public static ScanResult scanResult() { return isSpiOnly() ? null : IGuiceContext.instance().getScanResult(); }

    private static final class Registered {
        static final List<Class<?>> CLASSES;
        static final List<Package> PACKAGES;
        static {
            var providers = ServiceLoader.load(IGuiceDiscovery.class).stream().map(ServiceLoader.Provider::get)
                    .sorted(Comparator.comparingInt((IGuiceDiscovery p) -> p.sortOrder())
                            .thenComparing(p -> p.getClass().getName())).toList();
            Set<Class<?>> classes = new LinkedHashSet<>();
            Set<Package> packages = new LinkedHashSet<>();
            for (IGuiceDiscovery<?> provider : providers) {
                classes.addAll(Objects.requireNonNull(provider.classes(), "discovery classes"));
                packages.addAll(Objects.requireNonNull(provider.packages(), "discovery packages"));
            }
            classes.forEach(type -> packages.add(type.getPackage()));
            CLASSES = List.copyOf(classes);
            PACKAGES = List.copyOf(packages);
        }
    }
    public static List<Class<?>> registeredClasses() { return Registered.CLASSES; }
    public static List<Package> registeredPackages() { return Registered.PACKAGES; }

    private static List<Class<?>> classes(Predicate<Class<?>> match, Function<ScanResult, ClassInfoList> scanQuery) {
        Set<Class<?>> result = new LinkedHashSet<>();
        registeredClasses().stream().filter(match).forEach(result::add);
        if (!isSpiOnly()) for (var info : scanQuery.apply(IGuiceContext.instance().getScanResult()))
            result.add(ClassLoading.loadClass(info));
        return List.copyOf(result);
    }
    public static List<Class<?>> annotatedClasses(Class<? extends Annotation> annotation) {
        return classes(type -> type.isAnnotationPresent(annotation), scan -> scan.getClassesWithAnnotation(annotation));
    }
    public static List<Class<?>> classesWithMethodAnnotation(Class<? extends Annotation> annotation) {
        return classes(type -> Arrays.stream(type.getDeclaredMethods()).anyMatch(method -> method.isAnnotationPresent(annotation)),
                scan -> scan.getClassesWithMethodAnnotation(annotation));
    }
    public static List<Class<?>> classesWithFieldAnnotation(Class<? extends Annotation> annotation) {
        return classes(type -> Arrays.stream(type.getDeclaredFields()).anyMatch(field -> field.isAnnotationPresent(annotation)),
                scan -> scan.getAllClasses().filter(info -> info.hasDeclaredFieldAnnotation(annotation)));
    }
    public static List<Class<?>> implementations(Class<?> service) {
        return classes(type -> service.isAssignableFrom(type) && type != service,
                scan -> scan.getAllClassesImplementing(service)).stream().filter(Discovery::isConcrete).toList();
    }
    public static boolean isConcrete(Class<?> type) { return !type.isInterface() && !Modifier.isAbstract(type.getModifiers()); }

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
            Set<io.github.classgraph.ClassInfo> infos = new LinkedHashSet<>(scan.getClassesWithAnnotation(annotation));
            Repeatable repeatable = annotation.getAnnotation(Repeatable.class);
            if (repeatable != null) infos.addAll(scan.getClassesWithAnnotation(repeatable.value()));
            for (var info : infos) {
                Class<?> type = ClassLoading.loadClass(info);
                elements.add(type.getSimpleName().equals("package-info") ? type.getPackage() : type);
            }
        }
        List<A> result = new ArrayList<>();
        for (var element : elements) result.addAll(Arrays.asList(element.getAnnotationsByType(annotation)));
        return List.copyOf(result);
    }
    public static boolean hasRegisteredAnnotation(String name) {
        return java.util.stream.Stream.concat(registeredClasses().stream(), registeredPackages().stream())
                .flatMap(element -> Arrays.stream(element.getAnnotations()))
                .anyMatch(annotation -> annotation.annotationType().getName().equals(name));
    }
}
