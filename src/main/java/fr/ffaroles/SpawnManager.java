package fr.ffaroles;

import fr.ffaroles.fx.Fx;
import fr.ffaroles.fx.Orb;
import fr.ffaroles.fx.Ring;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Spawn : hub 3D avec piedestaux de roles, zone protegee, respawn. */
public final class SpawnManager {

    private record Floater(Orb orb, Location base, double amp, double phase) { }

    private record Spinner(Ring ring, Location center, double radius, double speed, double tilt) { }

    private record Sparkle(Location at, Particle.DustOptions dust) { }

    private final FFARolesPlugin plugin;
    private Location spawn;

    private final List<Display> parts = new ArrayList<>();
    private final List<Display> texts = new ArrayList<>();
    private final List<Interaction> interactions = new ArrayList<>();
    private final List<Floater> floaters = new ArrayList<>();
    private final List<Spinner> spinners = new ArrayList<>();
    private final List<Sparkle> sparkles = new ArrayList<>();
    private final List<Chunk> ticketed = new ArrayList<>();
    private BukkitTask animTask;

    public SpawnManager(FFARolesPlugin plugin) {
        this.plugin = plugin;
    }

    // ---------- Config / acces ----------

    public void load() {
        FileConfiguration cfg = plugin.getConfig();
        String worldName = cfg.getString("spawn.world");
        if (worldName != null) {
            World world = Bukkit.getWorld(worldName);
            if (world != null) {
                spawn = new Location(world, cfg.getDouble("spawn.x"), cfg.getDouble("spawn.y"), cfg.getDouble("spawn.z"),
                        (float) cfg.getDouble("spawn.yaw"), (float) cfg.getDouble("spawn.pitch"));
            }
        }
        if (spawn != null) {
            Bukkit.getScheduler().runTaskLater(plugin, this::buildHub, 40L);
        }
    }

    public boolean hasSpawn() {
        return spawn != null && spawn.getWorld() != null;
    }

    public Location getSpawn() {
        return spawn == null ? null : spawn.clone();
    }

    public boolean teleportOnJoin() {
        return plugin.getConfig().getBoolean("spawn.teleport-on-join", true);
    }

    public void setSpawn(Location where) {
        spawn = new Location(where.getWorld(), where.getBlockX() + 0.5, where.getY(), where.getBlockZ() + 0.5,
                where.getYaw(), 0f);
        FileConfiguration cfg = plugin.getConfig();
        cfg.set("spawn.world", spawn.getWorld().getName());
        cfg.set("spawn.x", spawn.getX());
        cfg.set("spawn.y", spawn.getY());
        cfg.set("spawn.z", spawn.getZ());
        cfg.set("spawn.yaw", (double) spawn.getYaw());
        cfg.set("spawn.pitch", 0.0);
        plugin.saveConfig();
        buildHub();
    }

    public void teleport(Player player) {
        if (hasSpawn()) {
            player.teleport(spawn);
        }
    }

    public boolean inSafeZone(Location l) {
        if (!hasSpawn() || l.getWorld() == null || !l.getWorld().equals(spawn.getWorld())) {
            return false;
        }
        double radius = plugin.getConfig().getDouble("spawn.safe-radius", 16.0);
        return l.distanceSquared(spawn) <= radius * radius;
    }

    public void shutdown() {
        clearHub();
    }

    // ---------- Construction du hub 3D ----------

    private BlockDisplay blk(double dx, double dy, double dz, Material material, float sx, float sy, float sz, float yaw) {
        Location l = spawn.clone().add(dx, dy, dz);
        BlockDisplay display = Fx.block(l, material.createBlockData(), new Vector3f(sx, sy, sz), new Quaternionf().rotateY(yaw));
        parts.add(display);
        return display;
    }

    private void floater(Location at, Material core, Material shell, float size, double amp) {
        Orb orb = new Orb(at, core.createBlockData(), shell.createBlockData(), size);
        floaters.add(new Floater(orb, at.clone(), amp, ThreadLocalRandom.current().nextDouble(Math.PI * 2)));
    }

    private void spinner(Location center, Material material, Vector3f cube, int count, double radius, double speed, double tilt) {
        Ring ring = new Ring(center, material.createBlockData(), cube, count);
        spinners.add(new Spinner(ring, center.clone(), radius, speed, tilt));
    }

    public void buildHub() {
        clearHub();
        if (!hasSpawn()) {
            return;
        }
        World world = spawn.getWorld();
        keepLoaded(world);
        float diamond = (float) (Math.PI / 4);

        // sol : deux grandes plaques (carre + losange = etoile) et une rosace au centre
        blk(0, 0.06, 0, Material.BLACKSTONE, 21f, 0.12f, 21f, 0f);
        blk(0, 0.09, 0, Material.POLISHED_BLACKSTONE, 21f, 0.12f, 21f, diamond);
        float[] rosette = {0f, 0.39f, 0.785f, 1.18f};
        for (int i = 0; i < rosette.length; i++) {
            blk(0, 0.13 + 0.02 * i, 0, i % 2 == 0 ? Material.GOLD_BLOCK : Material.WHITE_CONCRETE,
                    7f - i * 1.2f, 0.06f, 7f - i * 1.2f, rosette[i]);
        }

        // 4 grands piliers avec orbe et anneau
        double[][] corners = {{11, 11}, {-11, 11}, {11, -11}, {-11, -11}};
        for (double[] c : corners) {
            blk(c[0], 0.4, c[1], Material.POLISHED_BLACKSTONE, 2.2f, 0.8f, 2.2f, 0f);
            blk(c[0], 6.0, c[1], Material.BLACKSTONE, 1.4f, 12f, 1.4f, 0f);
            blk(c[0], 12.2, c[1], Material.POLISHED_BLACKSTONE, 2.0f, 0.4f, 2.0f, diamond);
            Location top = spawn.clone().add(c[0], 14.2, c[1]);
            floater(top, Material.SEA_LANTERN, Material.LIGHT_BLUE_STAINED_GLASS, 1.6f, 0.4);
            spinner(top, Material.GOLD_BLOCK, new Vector3f(0.25f), 6, 1.7, 0.12, 0.04);
        }

        // coeur central : grosse orbe doree, anneaux, rayon de lumiere
        Location core = spawn.clone().add(0, 5.5, 0);
        blk(0, 0.2, 0, Material.GOLD_BLOCK, 3.2f, 0.4f, 3.2f, diamond);
        blk(0, 15.0, 0, Material.YELLOW_STAINED_GLASS, 0.5f, 30f, 0.5f, 0f);
        floater(core, Material.GOLD_BLOCK, Material.YELLOW_STAINED_GLASS, 3.0f, 0.3);
        spinner(core, Material.GOLD_BLOCK, new Vector3f(0.4f), 16, 4.2, 0.07, 0.0);
        spinner(core, Material.WHITE_CONCRETE, new Vector3f(0.35f), 12, 3.4, -0.11, 0.05);
        spinner(core, Material.LIGHT_BLUE_CONCRETE, new Vector3f(0.3f), 16, 5.2, 0.09, -0.04);

        // couronnes de cristaux en rotation lente autour de l'arene
        spinner(spawn.clone().add(0, 7, 0), Material.AMETHYST_BLOCK, new Vector3f(0.35f, 0.9f, 0.35f), 20, 12.5, 0.02, 0.0);
        spinner(spawn.clone().add(0, 10, 0), Material.SEA_LANTERN, new Vector3f(0.4f), 12, 9.5, -0.03, 0.0);
        spinner(spawn.clone().add(0, 3, 0), Material.PURPLE_CONCRETE, new Vector3f(0.3f, 0.3f, 0.3f), 24, 14.0, 0.015, 0.0);

        // titre
        texts.add(Fx.text(spawn.clone().add(0, 9.8, 0), Component.text("ARENE FFA", NamedTextColor.GOLD, TextDecoration.BOLD), 4f));
        texts.add(Fx.text(spawn.clone().add(0, 8.7, 0),
                Component.text("Clique sur un piedestal pour choisir ton role", NamedTextColor.GRAY), 1.4f));

        // piedestaux de roles en cercle
        List<Role> roles = new ArrayList<>(plugin.getRoleManager().all());
        int n = roles.size();
        double radius = Math.min(9.0, Math.max(6.5, n * 0.9));
        for (int i = 0; i < n; i++) {
            double angle = 2.0 * Math.PI * i / Math.max(1, n) + Math.PI / 4;
            buildPedestal(roles.get(i), Math.cos(angle) * radius, Math.sin(angle) * radius);
        }

        startAnimation();
    }

    private static Material concrete(NamedTextColor color) {
        if (color == NamedTextColor.AQUA) {
            return Material.LIGHT_BLUE_CONCRETE;
        }
        if (color == NamedTextColor.DARK_RED || color == NamedTextColor.RED) {
            return Material.RED_CONCRETE;
        }
        if (color == NamedTextColor.DARK_GRAY) {
            return Material.BLACK_CONCRETE;
        }
        if (color == NamedTextColor.GOLD || color == NamedTextColor.YELLOW) {
            return Material.ORANGE_CONCRETE;
        }
        if (color == NamedTextColor.GREEN || color == NamedTextColor.DARK_GREEN) {
            return Material.LIME_CONCRETE;
        }
        if (color == NamedTextColor.LIGHT_PURPLE || color == NamedTextColor.DARK_PURPLE) {
            return Material.PURPLE_CONCRETE;
        }
        if (color == NamedTextColor.BLUE || color == NamedTextColor.DARK_BLUE) {
            return Material.BLUE_CONCRETE;
        }
        return Material.WHITE_CONCRETE;
    }

    private static Material glass(Material concrete) {
        return Material.valueOf(concrete.name().replace("_CONCRETE", "_STAINED_GLASS"));
    }

    private void buildPedestal(Role role, double px, double pz) {
        Material conc = concrete(role.getColor());
        float diamond = (float) (Math.PI / 4);
        blk(px, 0.2, pz, Material.BLACKSTONE, 2.0f, 0.4f, 2.0f, 0f);
        blk(px, 0.8, pz, Material.POLISHED_BLACKSTONE, 1.3f, 0.8f, 1.3f, 0f);
        blk(px, 1.25, pz, conc, 1.7f, 0.12f, 1.7f, diamond);

        Location orbAt = spawn.clone().add(px, 3.0, pz);
        floater(orbAt, conc, glass(conc), 1.0f, 0.25);
        spinner(orbAt, conc, new Vector3f(0.18f), 8, 1.2, 0.15, 0.05);

        texts.add(Fx.text(spawn.clone().add(px, 4.7, pz), Component.text(role.getName(), role.getColor(), TextDecoration.BOLD), 1.8f));
        texts.add(Fx.text(spawn.clone().add(px, 4.2, pz), Component.text(role.getUniverse(), NamedTextColor.GRAY), 0.9f));

        sparkles.add(new Sparkle(orbAt, Fx.dust(role.getColor().red(), role.getColor().green(), role.getColor().blue(), 1.2f)));

        Location base = spawn.clone().add(px, 0.0, pz);
        Interaction hitbox = spawn.getWorld().spawn(base, Interaction.class, i -> {
            i.setInteractionWidth(2.0f);
            i.setInteractionHeight(3.5f);
            i.setResponsive(true);
            i.setPersistent(false);
            i.getPersistentDataContainer().set(plugin.getPedestalKey(), PersistentDataType.STRING, role.getId());
        });
        interactions.add(hitbox);
    }

    private void keepLoaded(World world) {
        int cx = spawn.getBlockX() >> 4;
        int cz = spawn.getBlockZ() >> 4;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                Chunk chunk = world.getChunkAt(cx + dx, cz + dz);
                chunk.addPluginChunkTicket(plugin);
                ticketed.add(chunk);
            }
        }
    }

    private void startAnimation() {
        animTask = new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                if (!hasSpawn() || spawn.getWorld().getNearbyPlayers(spawn, 60).isEmpty()) {
                    return;
                }
                t++;
                for (Floater f : floaters) {
                    Location at = f.base().clone().add(0, Math.sin(t * 0.07 + f.phase()) * f.amp(), 0);
                    f.orb().update(at, 1f + 0.05f * (float) Math.sin(t * 0.1 + f.phase()));
                }
                for (Spinner s : spinners) {
                    Vector u = new Vector(1, 0, 0);
                    Vector v = new Vector(0, 0, 1);
                    if (s.tilt() != 0.0) {
                        double w = t * s.tilt();
                        u = new Vector(Math.cos(w), 0, Math.sin(w));
                        v = new Vector(0, 1, 0);
                    }
                    s.ring().update(s.center(), s.radius(), t * s.speed(), u, v);
                }
                if (t % 8 == 0) {
                    for (double y = 0; y <= 24; y += 2.5) {
                        Fx.p(spawn.clone().add(0, y, 0), Particle.END_ROD, 1, 0.3, null);
                    }
                    for (Sparkle sparkle : sparkles) {
                        Fx.sphere(sparkle.at(), 0.9, 8, Particle.DUST, sparkle.dust());
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    public void clearHub() {
        if (animTask != null) {
            animTask.cancel();
            animTask = null;
        }
        for (Display display : parts) {
            Fx.remove(display);
        }
        parts.clear();
        for (Display display : texts) {
            Fx.remove(display);
        }
        texts.clear();
        for (Floater floater : floaters) {
            floater.orb().remove();
        }
        floaters.clear();
        for (Spinner spinner : spinners) {
            spinner.ring().remove();
        }
        spinners.clear();
        for (Interaction interaction : interactions) {
            if (interaction.isValid()) {
                interaction.remove();
            }
        }
        interactions.clear();
        sparkles.clear();
        for (Chunk chunk : ticketed) {
            chunk.removePluginChunkTicket(plugin);
        }
        ticketed.clear();
    }
}
