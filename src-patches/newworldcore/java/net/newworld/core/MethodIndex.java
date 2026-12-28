package net.newworld.core;

import java.lang.reflect.Method;
import java.util.*;

/** Share reflection metadata, never a receiver, link decision or method result. */
public final class MethodIndex {
    private MethodIndex() {}

    private static final ClassValue<Map<String, List<Method>>> BY_NAME = new ClassValue<>() {
        @Override protected Map<String, List<Method>> computeValue(Class<?> type) {
            var index = new HashMap<String, List<Method>>();
            for (Method method : type.getDeclaredMethods()) {
                index.computeIfAbsent(method.getName(), unused -> new ArrayList<>()).add(method);
            }
            index.replaceAll((name, methods) -> List.copyOf(methods));
            return Map.copyOf(index);
        }
    };

    public static List<Method> declared(Class<?> type, String name) {
        return BY_NAME.get(type).getOrDefault(name, List.of());
    }

    private static final ClassValue<List<Method>> HIERARCHY = new ClassValue<>() {
        @Override protected List<Method> computeValue(Class<?> type) {
            var methods = new ArrayList<Method>();
            for (Class<?> c = type; c != null; c = c.getSuperclass()) {
                Collections.addAll(methods, c.getDeclaredMethods());
            }
            return List.copyOf(methods);
        }
    };

    public static List<Method> hierarchy(Class<?> type) {
        return HIERARCHY.get(type);
    }
}
