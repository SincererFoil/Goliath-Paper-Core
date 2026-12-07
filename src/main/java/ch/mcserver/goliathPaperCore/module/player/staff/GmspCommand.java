package ch.mcserver.goliathPaperCore.module.player.staff;

import ch.mcserver.goliathPaperCore.GoliathPaperCore;
import ch.mcserver.goliathPaperCore.module.error.ErrorService;
import ch.mcserver.goliathPaperCore.module.player.PlayerObject;
import ch.mcserver.goliathPaperCore.module.player.PlayerObjectManager;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class GmspCommand implements CommandExecutor {

    private final PlayerObjectManager playerObjectManager;

    private ErrorService errorService;


    public GmspCommand(PlayerObjectManager playerObjectManager, ErrorService errorService) {
        this.playerObjectManager = playerObjectManager;
        this.errorService = errorService;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {

        if (!(sender instanceof Player player)) return false;

        PlayerObject playerObject = playerObjectManager.getPlayer(player.getUniqueId());

        if (playerObject == null) {
            errorService.generateErrorLog(player.getUniqueId(), player.getName(), "Failed to load player data", "PlayerObjectManager.getPlayer returned null for UUID", true);
            return false;
        }

        if (!playerObject.getPlayerOptions().isSfmode()) return false;

        GameMode gameMode = player.getGameMode() == GameMode.SPECTATOR ? GameMode.SURVIVAL : GameMode.SPECTATOR;

        player.setGameMode(gameMode);
        playerObject.getPlayerOptions().setGameMode(gameMode);

        return true;
    }
}
