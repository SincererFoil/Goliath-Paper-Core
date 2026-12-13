package ch.mcserver.goliathPaperCore.module.anticheat.checks;

import ch.mcserver.goliathPaperCore.common.service.FakePlayerUtil;
import ch.mcserver.goliathPaperCore.GoliathPaperCore;
import org.bukkit.Bukkit;
import org.bukkit.World;
import ch.mcserver.goliathPaperCore.module.anticheat.checks.invalid.InvalidA;
import ch.mcserver.goliathPaperCore.module.anticheat.checks.spawnerprotection.SpawnerProtectionA;
import ch.mcserver.goliathPaperCore.module.anticheat.data.CheckState;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.packetdata.PacketData;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.playerdata.PlayerData;
import ch.mcserver.goliathPaperCore.module.anticheat.flag.FlagManager;

import java.util.ArrayList;
import java.util.List;

public class CheckManager {

    private final List<Check> checks;
    private final PlayerData playerData;
    private final PlayerData mainThreadData;

    public CheckManager(PlayerData playerData, FlagManager flagManager, FakePlayerUtil fakePlayerUtil) {
        this.playerData = playerData;
        this.mainThreadData = new PlayerData(playerData.getUuid(), playerData.getUsername(), flagManager, fakePlayerUtil, false);
        this.checks = new ArrayList<>();
        // Initializes Invalid A check
        checks.add(new InvalidA(playerData, flagManager));
        checks.add(new SpawnerProtectionA(mainThreadData, flagManager, fakePlayerUtil));
    }

    public void handle(PacketData data) {
        for (Check check : checks) {
            if (check.getPacketTypes().contains(data.packetType())) {
                if (check instanceof SpawnerProtectionA) {
                    World world = playerData.getWorld();
                    long worldVersion = playerData.getWorldVersion();
                    double x = playerData.getX();
                    double y = playerData.getY();
                    double z = playerData.getZ();
                    boolean initialized = playerData.isPositionInitialized();
                    long lastActionTime = playerData.getLastActionTime();
                    Bukkit.getScheduler().runTask(GoliathPaperCore.getInstance(), () -> {
                        synchronized (playerData) {
                            if (!playerData.isOnline() || playerData.getWorldVersion() != worldVersion) {
                                return;
                            }
                            mainThreadData.setWorld(world);
                            mainThreadData.setX(x);
                            mainThreadData.setY(y);
                            mainThreadData.setZ(z);
                            mainThreadData.setPositionInitialized(initialized);
                            mainThreadData.setLastActionTime(lastActionTime);
                            check.decayViolations();
                            check.handle(data);
                        }
                    });
                } else {
                    check.decayViolations();
                    check.handle(data);
                }
            }
        }
    }

    public List<CheckState> createStates() {

        List<CheckState> states = new ArrayList<>();

        for (Check check : checks) {
            states.add(check.createState());
        }
        return states;
    }

    public void applyStates(List<CheckState> states) {
        states.forEach(state -> {checks.stream().filter(check -> check.getFlagType().name().equals(state.checkId())).findFirst().ifPresent(check -> {check.applyState(state);});});
    }

}
