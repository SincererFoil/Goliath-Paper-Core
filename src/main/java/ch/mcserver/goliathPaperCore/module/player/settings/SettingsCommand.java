package ch.mcserver.goliathPaperCore.module.player.settings;

import ch.mcserver.goliathPaperCore.module.error.ErrorService;
import ch.mcserver.goliathPaperCore.module.player.PlayerObject;
import ch.mcserver.goliathPaperCore.module.player.PlayerObjectManager;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SettingsCommand implements CommandExecutor {

    private final PlayerObjectManager playerObjectManager;

    private ErrorService errorService;

    private PlayerSettingsService playerSettingsService;

    public  SettingsCommand(PlayerObjectManager playerObjectManager, ErrorService errorService, PlayerSettingsService playerSettingsService) {
        this.playerObjectManager = playerObjectManager;
        this.errorService = errorService;
        this.playerSettingsService = playerSettingsService;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {

        if (!(sender instanceof Player player)) {
            return false;
        }

        PlayerObject playerObject = playerObjectManager.getPlayer(player.getUniqueId());

        if (playerObject == null) {
            errorService.generateErrorLog(player.getUniqueId(), player.getName(), "Failed to load player object", "playerObjectManager.getPlayer() returned null", true);
            return false;
        }

        if (playerObject.getClientVersion().isNewerThan(ClientVersion.V_1_21_11)) {
            player.sendMessage(Component.text("This Feature is currently in maintenance, please try later again.", NamedTextColor.RED));
            player.sendActionBar(Component.text("This Feature is currently in maintenance, please try later again.", NamedTextColor.RED));
            return true;
        } else {
            playerSettingsService.showSettingsGui(player);
            return true;
        }

    }
}
