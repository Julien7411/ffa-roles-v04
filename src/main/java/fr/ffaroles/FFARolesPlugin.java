package fr.ffaroles;

import fr.ffaroles.fx.Fx;
import fr.ffaroles.roles.GojoRole;
import fr.ffaroles.roles.MegumiRole;
import fr.ffaroles.roles.NobaraRole;
import fr.ffaroles.roles.SukunaRole;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class FFARolesPlugin extends JavaPlugin {

    private RoleManager roleManager;
    private NamespacedKey roleItemKey;
    private NamespacedKey pedestalKey;
    private SpawnManager spawnManager;

    @Override
    public void onEnable() {
        roleItemKey = new NamespacedKey(this, "role_item");
        pedestalKey = new NamespacedKey(this, "pedestal_role");
        roleManager = new RoleManager(this);
        spawnManager = new SpawnManager(this);

        // Jujutsu Kaisen
        roleManager.register(new GojoRole(this));
        roleManager.register(new SukunaRole(this));
        roleManager.register(new MegumiRole(this));
        roleManager.register(new NobaraRole(this));

        getServer().getPluginManager().registerEvents(new RoleListener(this), this);

        RoleCommand command = new RoleCommand(this);
        PluginCommand pluginCommand = getCommand("role");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }

        SpawnCommand spawnCommand = new SpawnCommand(this);
        for (String name : new String[]{"setspawn", "spawn"}) {
            PluginCommand c = getCommand(name);
            if (c != null) {
                c.setExecutor(spawnCommand);
            }
        }

        roleManager.startHud();
        spawnManager.load();
        getLogger().info(roleManager.all().size() + " roles charges.");
    }

    @Override
    public void onDisable() {
        if (roleManager != null) {
            roleManager.shutdown();
        }
        if (spawnManager != null) {
            spawnManager.shutdown();
        }
        Fx.removeAll();
    }

    public RoleManager getRoleManager() {
        return roleManager;
    }

    public SpawnManager getSpawnManager() {
        return spawnManager;
    }

    public NamespacedKey getPedestalKey() {
        return pedestalKey;
    }

    public NamespacedKey getRoleItemKey() {
        return roleItemKey;
    }
}
