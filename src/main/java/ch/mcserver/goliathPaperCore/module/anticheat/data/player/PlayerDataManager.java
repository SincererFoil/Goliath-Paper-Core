package ch.mcserver.goliathPaperCore.module.anticheat.data.player;

import ch.mcserver.goliathPaperCore.common.service.FakePlayerUtil;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.playerdata.PlayerData;
import ch.mcserver.goliathPaperCore.module.anticheat.flag.FlagManager;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {

    private final Map<UUID, PlayerData> playerDataMap = new ConcurrentHashMap<>();
    private final FlagManager flagManager;
    private final FakePlayerUtil fakePlayerUtil;

    public PlayerDataManager(FlagManager flagManager, FakePlayerUtil fakePlayerUtil) {
        this.flagManager = flagManager;
        this.fakePlayerUtil = fakePlayerUtil;
    }

    public PlayerData create(UUID uuid, String username) {
        PlayerData playerData = new PlayerData(uuid, username, flagManager, fakePlayerUtil);

        playerDataMap.put(uuid, playerData);
        return playerData;
    }

    public PlayerData get(UUID uuid) {
        return playerDataMap.get(uuid);
    }

    public void remove(UUID uuid) {
        playerDataMap.remove(uuid);
    }

    public List<PlayerData> getAll() {
        return new ArrayList<>(playerDataMap.values());
    }


}