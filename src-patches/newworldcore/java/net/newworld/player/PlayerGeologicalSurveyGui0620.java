package net.newworld.player;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Shared survey card bounds and transport. */
public final class PlayerGeologicalSurveyGui0620 {
    private PlayerGeologicalSurveyGui0620() {}

    public static boolean isGeologyButton(Object screen, double mouseX, double mouseY) {
        if (screen == null) return false;
        try {
            if (intField(screen, "tab") != 1) return false;
            int left = (intField(screen, "width") - 540) / 2;
            int top = (intField(screen, "height") - 300) / 2;
            int x = left + 266;
            int y = top + 158;
            return mouseX >= x && mouseX < x + 220 && mouseY >= y && mouseY < y + 42;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void sendSurveyMode(int mode) throws Exception {
        if (!isReadOnlyPoll(mode) && !(PlayerEmergency0710.isRequest(mode) && PlayerShipLink0680.emergencyAvailable()) && !PlayerShipLink0680.clientAllowed()) return;
        Class<?> payloadType = Class.forName("net.newworld.player.PlayerFieldSurveyPayload");
        Constructor<?> constructor = payloadType.getConstructor(int.class);
        Object payload = constructor.newInstance(mode);
        Class<?> distributor = Class.forName("net.neoforged.neoforge.network.PacketDistributor");
        for (Method method : distributor.getMethods()) {
            if (!method.getName().equals("sendToServer") || !Modifier.isStatic(method.getModifiers())) continue;
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isInstance(payload)) {
                method.invoke(null, payload);
                return;
            }
            if (parameters.length == 2 && parameters[0].isInstance(payload) && parameters[1].isArray()) {
                Object empty = Array.newInstance(parameters[1].getComponentType(), 0);
                method.invoke(null, payload, empty);
                return;
            }
        }
        throw new NoSuchMethodException("PacketDistributor.sendToServer");
    }

    public static boolean isReadOnlyPoll(int mode) { return mode == ExpeditionStatus.REQUEST || mode == 4 || mode == 5 || mode == PlayerAlerts0720.MODE; }

    private static int intField(Object target, String name) throws Exception {
        return ((Number) findField(target.getClass(), name).get(target)).intValue();
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(name);
    }
}
