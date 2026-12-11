package ch.mcserver.goliathPaperCore.module.anticheat.checks.invalid;

import ch.mcserver.goliathPaperCore.module.anticheat.checks.Check;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.packetdata.PacketData;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.playerdata.PlayerData;
import ch.mcserver.goliathPaperCore.module.anticheat.flag.FlagManager;
import ch.mcserver.goliathPaperCore.module.anticheat.flag.FlagType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;

import java.util.Set;

public class InvalidB extends Check {

    public InvalidB(PlayerData playerData, FlagManager flagManager) {
        super(playerData, FlagType.INVALID_B, flagManager);
    }

    @Override
    public void handle(PacketData event) {
    }

    @Override
    public Set<PacketTypeCommon> getPacketTypes() {
        return Set.of();
    }
}
