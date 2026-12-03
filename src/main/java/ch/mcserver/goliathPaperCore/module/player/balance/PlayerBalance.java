package ch.mcserver.goliathPaperCore.module.player.balance;

import java.math.BigDecimal;
import java.util.UUID;

public class PlayerBalance {

    private final UUID playerUuid;

    private BigDecimal money;

    private long shards;


    public PlayerBalance(UUID playerUuid, BigDecimal money, long shards) {
        this.playerUuid = playerUuid;
        this.money = money;
        this.shards = shards;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public BigDecimal getMoney() {
        return money;
    }

    public long getShards() {
        return shards;
    }

    public void setMoney(BigDecimal money) {
        this.money = money;
    }

    public void setShards(long shards) {
        this.shards = shards;
    }

}
