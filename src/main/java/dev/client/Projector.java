package dev.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * World -> GUI-screen projection using the real render camera (works in first and third person).
 * Call begin() once per frame, then project() for every point.
 * If the three Camera calls below don't compile on your version, they are the only lines to adjust.
 */
public final class Projector {
    private static Vec3 eye = Vec3.ZERO;
    private static double fx, fy, fz, rx, ry, rz, ux, uy, uz, fovScale = 1;

    private Projector() {}

    public static void begin(Minecraft mc) {
        Camera cam = mc.gameRenderer.getMainCamera();
        eye = cam.position();
        double yaw = Math.toRadians(cam.yRot());
        double pitch = Math.toRadians(cam.xRot());
        double cp = Math.cos(pitch);
        fx = -Math.sin(yaw) * cp;  fy = -Math.sin(pitch);  fz = Math.cos(yaw) * cp;   // forward
        rx = -Math.cos(yaw);       ry = 0;                 rz = -Math.sin(yaw);       // right
        ux = ry * fz - rz * fy;    uy = rz * fx - rx * fz; uz = rx * fy - ry * fx;    // up = right x forward
        fovScale = 1.0 / Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);       // vertical FOV
    }

    /** @return {x, y} in GUI coordinates, or null if the point is behind the camera. */
    public static double[] project(Vec3 w, int screenW, int screenH) {
        double dx = w.x - eye.x, dy = w.y - eye.y, dz = w.z - eye.z;
        double z = dx * fx + dy * fy + dz * fz;
        if (z < 0.05) return null;
        double x = dx * rx + dy * ry + dz * rz;
        double y = dx * ux + dy * uy + dz * uz;
        double scale = (screenH / 2.0) * fovScale;
        return new double[]{screenW / 2.0 + x / z * scale, screenH / 2.0 - y / z * scale};
    }

    /** Small filled square at a world point. */
    public static void dot(net.minecraft.client.gui.GuiGraphics g, Vec3 world, int argb, int size) {
        double[] p = project(world, g.guiWidth(), g.guiHeight());
        if (p == null) return;
        int x = (int) Math.round(p[0]), y = (int) Math.round(p[1]);
        g.fill(x, y, x + size, y + size, argb);
    }
}
