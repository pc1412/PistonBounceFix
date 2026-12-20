package kr.oscc.pistonbouncefix;

/** Testable geometric checks which do not depend on Bukkit or Minecraft internals. */
final class BounceGeometry {
    private static final double MIN_OVERLAP = 1e-5;

    private BounceGeometry() {}

    static boolean horizontalContact(double minX, double maxX, double minZ, double maxZ,
                                     int slimeX, int slimeZ) {
        return Math.min(maxX, slimeX + 1.0) - Math.max(minX, slimeX) > MIN_OVERLAP
            && Math.min(maxZ, slimeZ + 1.0) - Math.max(minZ, slimeZ) > MIN_OVERLAP;
    }

    static boolean initialContact(double feetY, int slimeY, double tolerance) {
        return Math.abs(feetY - (slimeY + 1.0)) <= tolerance + MIN_OVERLAP;
    }

    static boolean finalContact(double feetY, int slimeY, double tolerance) {
        // A player that has already bounced clear of the new surface is not corrected.
        return Math.abs(feetY - (slimeY + 2.0)) <= tolerance + MIN_OVERLAP;
    }

    static double launchVelocity(double currentY, double configured) {
        // We must send a velocity packet for a player stuck on the surface, even if
        // the server already has the vanilla upward velocity. Never add the speeds.
        return Math.max(currentY, configured);
    }
}
