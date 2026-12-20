package kr.oscc.pistonbouncefix;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

/** Paper-API-only experimental workaround; does not emulate the Fabric mixins. */
public final class PistonBounceFixPaper extends JavaPlugin implements Listener {
    private final Map<UUID, List<Contact>> pending = new HashMap<>();
    private boolean enabled;
    private boolean debug;
    private int delayTicks;
    private double launchVelocity;
    private double tolerance;

    private record Contact(UUID worldId, int x, int y, int z) {}

    @Override
    public void onEnable() {
        saveDefaultConfig();
        enabled = getConfig().getBoolean("enabled", true);
        debug = getConfig().getBoolean("debug", false);
        delayTicks = Math.max(1, Math.min(5, getConfig().getInt("delay-ticks", 3)));
        launchVelocity = bounded(getConfig().getDouble("launch-velocity", 1.0), 0.1, 1.0, 1.0);
        tolerance = bounded(getConfig().getDouble("contact-tolerance", 0.20), 0.05, 0.25, 0.20);

        if (enabled) {
            getServer().getPluginManager().registerEvents(this, this);
        }
        getLogger().info("Paper API-only upward slime piston workaround (" + getPluginMeta().getVersion() + "): "
            + (enabled ? "enabled" : "disabled") + ", delay=" + delayTicks
            + ", velocity=" + launchVelocity + ", tolerance=" + tolerance);
    }

    @Override
    public void onDisable() {
        pending.clear();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (!enabled || event.getDirection() != BlockFace.UP) {
            return;
        }

        // MONITOR observes the already-authorized extension; do not change the event.
        for (Block slime : event.getBlocks()) {
            if (slime.getType() != Material.SLIME_BLOCK) {
                continue;
            }
            World world = slime.getWorld();
            int x = slime.getX(), y = slime.getY(), z = slime.getZ();
            double top = y + 1.0;
            BoundingBox search = new BoundingBox(x, top - tolerance, z,
                                                x + 1.0, top + tolerance + 0.01, z + 1.0);
            Contact contact = new Contact(world.getUID(), x, y, z);
            for (Entity entity : world.getNearbyEntities(search, e -> e instanceof Player)) {
                Player player = (Player) entity;
                if (!eligible(player)) {
                    continue;
                }
                BoundingBox feet = player.getBoundingBox();
                if (!touches(feet, contact)
                        || !BounceGeometry.initialContact(feet.getMinY(), y, tolerance)) {
                    continue;
                }
                UUID playerId = player.getUniqueId();
                List<Contact> contacts = pending.get(playerId);
                if (contacts == null) {
                    contacts = new ArrayList<>();
                    pending.put(playerId, contacts);
                    // At most one scheduled correction per player during the observation window.
                    getServer().getScheduler().runTaskLater(this, () -> correct(playerId), delayTicks);
                    log("Candidate " + player.getName() + " at slime " + x + "," + y + "," + z);
                }
                if (!contacts.contains(contact)) {
                    contacts.add(contact);
                }
            }
        }
    }

    private void correct(UUID playerId) {
        List<Contact> contacts = pending.remove(playerId);
        if (contacts == null || !enabled) {
            return;
        }
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline() || !eligible(player)) {
            return;
        }
        World world = player.getWorld();
        BoundingBox feet = player.getBoundingBox();

        for (Contact contact : contacts) {
            if (!world.getUID().equals(contact.worldId())
                    || !world.isChunkLoaded(contact.x() >> 4, contact.z() >> 4)
                    || !touches(feet, contact)
                    || !BounceGeometry.finalContact(feet.getMinY(), contact.y(), tolerance)) {
                continue;
            }
            // Confirm that the observed slime actually moved into the destination.
            // Skip unfinished, reversed or otherwise changed piston movements.
            if (world.getBlockAt(contact.x(), contact.y() + 1, contact.z()).getType()
                    != Material.SLIME_BLOCK) {
                continue;
            }
            Vector velocity = player.getVelocity();
            double previousY = velocity.getY();
            velocity.setY(BounceGeometry.launchVelocity(previousY, launchVelocity));
            player.setVelocity(velocity);
            log("Corrected " + player.getName() + ": Y " + previousY + " -> " + velocity.getY());
            return;
        }
        log("Skipped " + player.getName() + ": slime not at destination or player no longer on surface");
    }

    private static boolean touches(BoundingBox box, Contact contact) {
        return BounceGeometry.horizontalContact(box.getMinX(), box.getMaxX(), box.getMinZ(),
            box.getMaxZ(), contact.x(), contact.z());
    }

    private static boolean eligible(Player player) {
        return !player.isDead() && player.getGameMode() != GameMode.SPECTATOR
            && !player.isFlying() && !player.isGliding() && !player.isInsideVehicle()
            && !player.isSwimming();
    }

    private static double bounded(double value, double min, double max, double fallback) {
        return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
    }

    private void log(String message) {
        if (debug) {
            getLogger().info(message);
        }
    }
}
