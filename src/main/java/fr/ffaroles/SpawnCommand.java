package fr.ffaroles;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /setspawn (admin) construit le hub 3D ici, /spawn y ramene le joueur. */
public final class SpawnCommand implements CommandExecutor {

    private final FFARolesPlugin plugin;

    public SpawnCommand(FFARolesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Commande reservee aux joueurs.");
            return true;
        }
        SpawnManager spawn = plugin.getSpawnManager();
        if (command.getName().equalsIgnoreCase("setspawn")) {
            if (!player.hasPermission("ffaroles.admin")) {
                player.sendMessage(Component.text("Tu n'as pas la permission.", NamedTextColor.RED));
                return true;
            }
            spawn.setSpawn(player.getLocation());
            player.sendMessage(Component.text("Spawn defini ici : le hub 3D est construit autour de toi.", NamedTextColor.GREEN));
            player.sendMessage(Component.text("Place-toi sur un sol plat et degage (environ 25 x 25 blocs).", NamedTextColor.GRAY));
            return true;
        }
        if (!spawn.hasSpawn()) {
            player.sendMessage(Component.text("Aucun spawn n'est defini.", NamedTextColor.RED));
            return true;
        }
        spawn.teleport(player);
        return true;
    }
}
