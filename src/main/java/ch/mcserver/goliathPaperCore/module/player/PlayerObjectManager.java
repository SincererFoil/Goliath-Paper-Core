package ch.mcserver.goliathPaperCore.module.player;

import ch.mcserver.goliathPaperCore.GoliathPaperCore;
import ch.mcserver.goliathPaperCore.module.error.ErrorService;
import ch.mcserver.goliathPaperCore.module.history.snapshot.HistorySnapshot;
import ch.mcserver.goliathPaperCore.module.nametag.PlayerNametagManager;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerObjectManager implements Listener {

    private final ErrorService errorService;

    private final HistorySnapshot historySnapshot;

    private final PlayerNametagManager playerNametagManager = new PlayerNametagManager();

    private final Map<UUID, PlayerObject> players = new HashMap<>();



    public PlayerObjectManager(ErrorService errorService, HistorySnapshot historySnapshot) {
        this.errorService = errorService;
        this.historySnapshot = historySnapshot;
    }


    public void addPlayer(PlayerObject playerObject) {
        players.put(playerObject.getPlayerUuid(), playerObject);
    }



    public PlayerObject getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public boolean hasPlayer(UUID uuid) {
        return players.containsKey(uuid);
    }

    public void removePlayer(UUID uuid) {
        players.remove(uuid);
    }

    @EventHandler
    public void onPlayerConnect(PlayerJoinEvent event) {

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        PlayerObject playerObject;
        try {
            playerObject = GoliathPaperCore.playerRepository.loadPlayer(uuid);
        } catch (Exception exception) {
            errorService.generateErrorLog(uuid, player.getName(), "Failed to load player data", exception.toString(), true);
            return;
        }



        if (playerObject == null) {
            errorService.generateErrorLog(uuid, player.getName(), "Failed to load player data", "PlayerRepository.loadPlayer returned null for UUID " + uuid, true);
            return;
        }

        player.setGameMode(playerObject.getPlayerOptions().getGameMode());

        addPlayer(playerObject);
        playerNametagManager.updateNametag(player, playerObject);

        ClientVersion version = PacketEvents.getAPI().getPlayerManager().getClientVersion(player);

        playerObject.setClientVersion(version);
    }


    @EventHandler
    public void onPlayerDisconnect(PlayerQuitEvent event) {

        Player player = event.getPlayer();

        PlayerObject playerObject = getPlayer(player.getUniqueId());

        if (playerObject == null) {
            return;
        }


        try {

            GoliathPaperCore.playerRepository.savePlayerDataOnly(playerObject);

        } catch (Exception e) {
            errorService.generateErrorLog(player.getUniqueId(), player.getName(), "Failed to save player data", e.toString(), false);
        }

        String serverName = GoliathPaperCore.config.node("server", "name").getString("unknown");

        UUID historyId = UUID.randomUUID();

        try {
            GoliathPaperCore.getHistoryRepository().createEvent(player.getUniqueId(), "Disconnect", "PlayerQuit DISCONNECTING FREE", serverName, historyId.toString());

            historySnapshot.createSnapshot(player, historyId, "Disconnect");
        } catch (Exception e) {
            errorService.generateErrorLog(player.getUniqueId(), player.getName(), "Failed to create a History Log", e.toString(), false);
        } finally {
            removePlayer(player.getUniqueId());
        }



    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();
        PlayerObject playerObject = getPlayer(player.getUniqueId());
        if (playerObject == null) return;

        GameMode newGameMode = event.getNewGameMode();

        try {
            GoliathPaperCore.playerRepository.updateGameMode(player.getUniqueId(), newGameMode);
            playerObject.getPlayerOptions().setGameMode(newGameMode);
        } catch (Exception exception) {
            event.setCancelled(true);
            errorService.generateErrorLog(
                    player.getUniqueId(), player.getName(),
                    "Failed to save game mode", exception.toString(), false
            );
        }
    }
}
