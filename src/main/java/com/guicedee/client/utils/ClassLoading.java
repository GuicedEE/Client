package com.guicedee.client.utils;

import io.github.classgraph.ClassInfo;
import com.guicedee.client.IGuiceContext;

import java.util.List;
import java.util.Objects;

/**
 * Loads discovered classes without initializing them. ClassGraph 6 retains metadata only;
 * the application owns the classloaders used to turn that metadata into runtime classes.
 */
public final class ClassLoading {
    private ClassLoading() {}

    /** Resolves registered application layers and boot modules, or the application's classloader. */
    public static Class<?> loadClass(ClassInfo classInfo) {
        Objects.requireNonNull(classInfo, "classInfo");
        var moduleInfo = classInfo.getModuleInfo();
        if (moduleInfo != null && moduleInfo.getModuleReference() != null) {
            java.util.Map<Module, ModuleLayer> owners = new java.util.LinkedHashMap<>();
            for (Class<?> root : IGuiceContext.scanRoots) {
                ModuleLayer layer = root.getModule().getLayer();
                if (layer != null && matchesLayer(classInfo, layer))
                    owners.put(layer.findModule(moduleInfo.getName()).orElseThrow(), layer);
            }
            if (matchesLayer(classInfo, ModuleLayer.boot()))
                owners.put(ModuleLayer.boot().findModule(moduleInfo.getName()).orElseThrow(), ModuleLayer.boot());
            if (owners.size() > 1)
                throw new IllegalArgumentException("Ambiguous module layers for " + classInfo.getName()
                        + "; use loadClassFromLayer(metadata, applicationLayer)");
            if (owners.size() == 1)
                return loadClassFromLayer(classInfo, owners.values().iterator().next());
            // Preserve application-owned context loaders, but verify the resolved namespace.
            Class<?> candidate = loadClass(classInfo, Thread.currentThread().getContextClassLoader());
            ModuleLayer candidateLayer = candidate.getModule().getLayer();
            if (candidateLayer != null
                    && matchesLayer(classInfo, candidateLayer)
                    && candidate.getModule().getName().equals(moduleInfo.getName())) return candidate;
            throw new IllegalArgumentException("No registered layer owns " + classInfo.getName()
                    + "; use registerModule(ApplicationClass.class) or loadClassFromLayer(metadata, applicationLayer)");
        }
        var location = classInfo.getClasspathElementURI();
        java.util.Set<ClassLoader> owners = new java.util.LinkedHashSet<>();
        for (Class<?> root : IGuiceContext.scanRoots) {
            if (!root.getModule().isNamed() && Objects.equals(location, codeSource(root)))
                owners.add(root.getClassLoader());
        }
        if (owners.size() > 1)
            throw new IllegalArgumentException("Ambiguous classloaders for " + classInfo.getName()
                    + "; use loadClass(metadata, applicationClassLoader)");
        if (owners.size() == 1) {
            Class<?> candidate = loadClass(classInfo, owners.iterator().next());
            if (Objects.equals(location, codeSource(candidate))) return candidate;
            throw new IllegalArgumentException(
                    "Application loader resolved a different source for " + classInfo.getName());
        }
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = ClassLoading.class.getClassLoader();
        }
        return loadClass(classInfo, loader);
    }

    private static java.net.URI codeSource(Class<?> type) {
        var source = type.getProtectionDomain().getCodeSource();
        if (source == null) return null;
        try {
            return source.getLocation().toURI();
        } catch (java.net.URISyntaxException invalid) {
            throw new IllegalArgumentException("Invalid code source for " + type.getName(), invalid);
        }
    }

    /** Resolve metadata in its owning layer without initializing the class or consulting another namespace. */
    public static Class<?> loadClassFromLayer(ClassInfo classInfo, ModuleLayer layer) {
        Objects.requireNonNull(classInfo, "classInfo");
        Objects.requireNonNull(layer, "layer");
        if (!matchesLayer(classInfo, layer))
            throw new IllegalArgumentException(
                    "Metadata does not belong to the supplied layer: " + classInfo.getName());
        Module module = layer.findModule(classInfo.getModuleInfo().getName()).orElseThrow();
        try {
            Class<?> loaded = Class.forName(module, classInfo.getName());
            if (loaded != null) return loaded;
        } catch (LinkageError failure) {
            throw new IllegalArgumentException("Unable to load discovered class " + classInfo.getName(), failure);
        }
        throw new IllegalArgumentException("Unable to load discovered class " + classInfo.getName());
    }

    private static boolean matchesLayer(ClassInfo classInfo, ModuleLayer layer) {
        var metadata = classInfo.getModuleInfo();
        return metadata != null
                && metadata.getModuleReference() != null
                && layer.configuration()
                        .findModule(metadata.getName())
                        .map(module -> module.reference().equals(metadata.getModuleReference()))
                        .orElse(false);
    }

    /** Use the same application-owned loader that was supplied to the scanner. */
    public static Class<?> loadClass(ClassInfo classInfo, ClassLoader loader) {
        Objects.requireNonNull(classInfo, "classInfo");
        try {
            return Class.forName(classInfo.getName(), false, loader);
        } catch (ClassNotFoundException | LinkageError e) {
            throw new IllegalArgumentException("Unable to load discovered class " + classInfo.getName(), e);
        }
    }

    public static List<Class<?>> loadClasses(Iterable<ClassInfo> classes) {
        var loaded = new java.util.ArrayList<Class<?>>();
        for (ClassInfo classInfo : classes) {
            loaded.add(loadClass(classInfo));
        }
        return List.copyOf(loaded);
    }

    public static <T> List<Class<? extends T>> loadClasses(Iterable<ClassInfo> classes, Class<T> type) {
        var loaded = new java.util.ArrayList<Class<? extends T>>();
        for (ClassInfo classInfo : classes) {
            loaded.add(loadClass(classInfo).asSubclass(type));
        }
        return List.copyOf(loaded);
    }
}
