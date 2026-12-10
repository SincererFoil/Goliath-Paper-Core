package ch.mcserver.goliathPaperCore.module.player;


import ch.mcserver.goliathPaperCore.module.player.balance.PlayerBalance;
import ch.mcserver.goliathPaperCore.module.player.options.PlayerOptions;
import ch.mcserver.goliathPaperCore.module.player.settings.PlayerSettings;
import ch.mcserver.goliathPaperCore.module.player.stats.PlayerStatistics;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;

import java.util.UUID;

public class PlayerObject {

    private final UUID playerUuid;

    private String username;

    private long firstJoin;

    private long lastJoin;


    private PlayerBalance playerBalance;

    private PlayerOptions playerOptions;

    private PlayerSettings playerSettings;

    private PlayerStatistics playerStatistics;

    private ClientVersion clientVersion;

    public PlayerObject(UUID playerUuid, String username, long firstJoin, long lastJoin, PlayerBalance playerBalance, PlayerOptions playerOptions, PlayerSettings playerSettings, PlayerStatistics playerStatistics) {
        this.playerUuid = playerUuid;
        this.username = username;
        this.firstJoin = firstJoin;
        this.lastJoin = lastJoin;
        this.playerBalance = playerBalance;
        this.playerOptions = playerOptions;
        this.playerSettings = playerSettings;
        this.playerStatistics = playerStatistics;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getFirstJoin() {
        return firstJoin;
    }

    public void setFirstJoin(long firstJoin) {
        this.firstJoin = firstJoin;
    }

    public long getLastJoin() {
        return lastJoin;
    }

    public void setLastJoin(long lastJoin) {
        this.lastJoin = lastJoin;
    }

    public PlayerBalance getPlayerBalance() {
        return playerBalance;
    }

    public void setPlayerBalance(PlayerBalance playerBalance) {
        this.playerBalance = playerBalance;
    }

    public PlayerOptions getPlayerOptions() {
        return playerOptions;
    }

    public void setPlayerOptions(PlayerOptions playerOptions) {
        this.playerOptions = playerOptions;
    }

    public PlayerSettings getPlayerSettings() {
        return playerSettings;
    }

    public void setPlayerSettings(PlayerSettings playerSettings) {
        this.playerSettings = playerSettings;
    }

    public PlayerStatistics getPlayerStatistics() {
        return playerStatistics;
    }

    public void setPlayerStatistics(PlayerStatistics playerStatistics) {
        this.playerStatistics = playerStatistics;
    }

    public ClientVersion getClientVersion() {
        return  clientVersion;
    }

    public  void setClientVersion(ClientVersion clientVersion) {
        this.clientVersion = clientVersion;
    }
}
