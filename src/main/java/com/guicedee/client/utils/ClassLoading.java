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
    private static final String CLASS_INFO = "classInfo";

    private ClassLoading() {}

    /** Resolves registered application layers and boot modules, or the application's classloader. */
    public static Class<?> loadClass(ClassInfo classInfo) {
        Objects.requireNonNull(classInfo, CLASS_INFO);
        var moduleInfo = classInfo.getModuleInfo();
        if (moduleInfo != null && moduleInfo.getModuleReference() != null) {
            return loadModuleClass(classInfo, moduleInfo.getName());
        }
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = ClassLoading.class.getClassLoader();
        }
        return loadClass(classInfo, loader);
    }

    private static Class<?> loadModuleClass(ClassInfo classInfo, String moduleName) {
        java.util.Map<Module, ModuleLayer> owners = new java.util.LinkedHashMap<>();
        for (Module module : IGuiceContext.scanModules) {
            addMatchingLayer(classInfo, moduleName, module.getLayer(), owners);
        }
        addMatchingLayer(classInfo, moduleName, ModuleLayer.boot(), owners);
        if (owners.size() > 1)
            throw new IllegalArgumentException("Ambiguous module layers for " + classInfo.getName()
                    + "; use loadClassFromLayer(metadata, applicationLayer)");
        if (owners.size() == 1)
            return loadClassFromLayer(classInfo, owners.values().iterator().next());
        // The runtime class must belong to the namespace described by the metadata.
        Class<?> candidate = loadClass(classInfo, Thread.currentThread().getContextClassLoader());
        Module candidateModule = candidate.getModule();
        if (candidateModule.getLayer() != null
                && moduleName.equals(candidateModule.getName())
                && matchesLayer(classInfo, candidateModule.getLayer())) return candidate;
        throw new IllegalArgumentException("No registered layer owns " + classInfo.getName()
                + "; use registerModule(ApplicationClass.class) or loadClassFromLayer(metadata, applicationLayer)");
    }

    private static void addMatchingLayer(
            ClassInfo classInfo, String moduleName, ModuleLayer layer, java.util.Map<Module, ModuleLayer> owners) {
        if (layer != null && matchesLayer(classInfo, layer)) {
            owners.put(layer.findModule(moduleName).orElseThrow(), layer);
        }
    }

    /** Resolve metadata in its owning layer without initializing the class or consulting another namespace. */
    public static Class<?> loadClassFromLayer(ClassInfo classInfo, ModuleLayer layer) {
        Objects.requireNonNull(classInfo, CLASS_INFO);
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
        Objects.requireNonNull(classInfo, CLASS_INFO);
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
