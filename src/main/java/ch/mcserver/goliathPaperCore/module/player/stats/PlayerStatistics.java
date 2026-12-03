package ch.mcserver.goliathPaperCore.module.player.stats;

import java.util.UUID;

public class PlayerStatistics {

    private final UUID playerUuid;

    private long kills;

    private long deaths;

    private long playtimeTicks;

    private long blocksPlaced;

    private long blocksBroken;

    private long mobsKilled;

    public PlayerStatistics(UUID playerUuid, long kills, long deaths, long playtimeTicks, long blocksPlaced, long blocksBroken, long mobsKilled) {
        this.playerUuid = playerUuid;
        this.kills = kills;
        this.deaths = deaths;
        this.playtimeTicks = playtimeTicks;
        this.blocksPlaced = blocksPlaced;
        this.blocksBroken = blocksBroken;
        this.mobsKilled = mobsKilled;
    }

    public UUID getplayerUuid() {
        return playerUuid;
    }

    public long getKills() {
        return kills;
    }

    public void setKills(long kills) {
        this.kills = kills;
    }

    public long getDeaths() {
        return deaths;
    }

    public void setDeaths(long deaths) {
        this.deaths = deaths;
    }

    public long getPlaytimeTicks() {
        return playtimeTicks;
    }

    public void setPlaytimeTicks(long playtimeTicks) {
        this.playtimeTicks = playtimeTicks;
    }

    public long getBlocksPlaced() {
        return blocksPlaced;
    }

    public void setBlocksPlaced(long blocksPlaced) {
        this.blocksPlaced = blocksPlaced;
    }

    public long getBlocksBroken() {
        return blocksBroken;
    }

    public void setBlocksBroken(long blocksBroken) {
        this.blocksBroken = blocksBroken;
    }

    public long getmobsKilled() {
        return mobsKilled;
    }

    public void setmobsKilled(long mobsKilled) {
        this.mobsKilled = mobsKilled;
    }
}
