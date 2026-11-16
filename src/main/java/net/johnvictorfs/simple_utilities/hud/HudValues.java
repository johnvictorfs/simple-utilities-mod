package net.johnvictorfs.simple_utilities.hud;

import net.johnvictorfs.simple_utilities.helpers.Colors;

/** HUD calculations kept independent of the client so boundary cases can be tested. */
public final class HudValues {
    private HudValues() {}

    public static int opaque(int color) {
        return color | 0xFF000000;
    }

    public static String coordinates(double x, double y, double z) {
        return (int) Math.floor(x) + ", " + (int) Math.floor(y) + ", " + (int) Math.floor(z);
    }

    public static String convertedCoordinates(double x, double z, double scale) {
        return "X: " + (int) Math.floor(x * scale) + ", Z: " + (int) Math.floor(z * scale);
    }

    public static String directionOffset(int x, int z) {
        return x > 0 ? "+X" : x < 0 ? "-X" : z > 0 ? "+Z" : "-Z";
    }

    public static double speed(double dx, double dz) {
        return Math.hypot(dx, dz) * 20;
    }

    public static String parseTime(long time) {
        long dayTime = Math.floorMod(time, 24000);
        long hours = (dayTime / 1000 + 6) % 24;
        long minutes = dayTime % 1000 * 60 / 1000;
        return (hours % 12 == 0 ? 12 : hours % 12) + ":"
                + (minutes < 10 ? "0" : "") + minutes + (hours >= 12 ? " PM" : " AM");
    }

    public static int durabilityColor(int remaining, int maximum, int defaultColor) {
        int color = defaultColor;
        if (remaining < maximum) color = Colors.lightGreen;
        if (remaining <= maximum / 1.5) color = Colors.lightYellow;
        if (remaining <= maximum / 2.5) color = Colors.lightOrange;
        if (remaining <= maximum / 4) color = Colors.lightRed;
        return opaque(color);
    }
}
