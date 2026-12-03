package ch.mcserver.goliathPaperCore.module.player.options;

import org.bukkit.GameMode;

import java.util.UUID;

public class PlayerOptions {

    private final UUID playerUuid;

    private boolean sfmode;

    private GameMode gameMode;

    private float flySpeed;

    public PlayerOptions(UUID playerUuid, boolean sfmode, GameMode gameMode, float flySpeed) {
        this.playerUuid = playerUuid;
        this.sfmode = sfmode;
        this.gameMode = gameMode;
        this.flySpeed = flySpeed;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public boolean isSfmode() {
        return sfmode;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public float getFlySpeed() {
        return flySpeed;
    }

    public void setSfmode(boolean sfmode) {
        this.sfmode = sfmode;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }

    public void setFlySpeed(float flySpeed) {
        this.flySpeed = flySpeed;
    }
}
