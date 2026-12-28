import net.newworld.core.MethodIndex;
import java.util.List;
import java.lang.reflect.Method;

public final class MethodIndexSmokeTest {
    private static class Parent {
        private String name() { return "parent"; }
    }
    private static final class Child extends Parent {
        private String name(int n) { return "int"; }
        private String name(String n) { return n; }
    }

    public static void main(String[] args) {
        List<Method> overloads = MethodIndex.declared(Child.class, "name");
        if (overloads.size() != 2 || overloads != MethodIndex.declared(Child.class, "name")
                || !MethodIndex.declared(Child.class, "missing").isEmpty()
                || MethodIndex.declared(Parent.class, "name").size() != 1)
            throw new AssertionError("Declared methods, cache or overloads");
        List<Method> inherited = MethodIndex.hierarchy(Child.class);
        var names = inherited.stream().filter(m -> m.getName().equals("name")).toList();
        if (inherited != MethodIndex.hierarchy(Child.class) || names.size() != 3
                || names.getFirst().getDeclaringClass() != Child.class
                || names.getLast().getDeclaringClass() != Parent.class)
            throw new AssertionError("Expected child methods before parent methods");
        for (var methods : List.of(overloads, inherited)) {
            try {
                methods.clear();
                throw new AssertionError("Mutable method list");
            } catch (UnsupportedOperationException expected) {
                // Consumers must not invalidate another screen's lookup.
            }
        }
        System.out.println("Ship method index smoke test passed.");
    }
}
