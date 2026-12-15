package dev.client;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** All version-specific input calls live here, so fixes are one-line. */
public final class Keys {
    private Keys() {}

    public static boolean isDown(int key) {
        if (key == GLFW.GLFW_KEY_UNKNOWN) return false;
        // If this doesn't compile on your version, try mc.getWindow().getWindow()
        long handle = Minecraft.getInstance().getWindow().handle();
        return GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
    }

    public static String name(int key) {
        if (key == GLFW.GLFW_KEY_UNKNOWN) return "NONE";
        String n = GLFW.glfwGetKeyName(key, 0);
        if (n != null) return n.toUpperCase();
        return switch (key) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCTRL";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            default -> "KEY_" + key;
        };
    }
}
