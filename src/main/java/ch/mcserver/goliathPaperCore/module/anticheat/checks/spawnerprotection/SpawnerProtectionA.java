package ch.mcserver.goliathPaperCore.module.anticheat.checks.spawnerprotection;

import ch.mcserver.goliathPaperCore.common.service.FakePlayerUtil;
import ch.mcserver.goliathPaperCore.module.anticheat.checks.Check;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.packetdata.BlockInteractPacketData;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.packetdata.DigPacketData;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.packetdata.PacketData;
import ch.mcserver.goliathPaperCore.module.anticheat.data.player.playerdata.PlayerData;
import ch.mcserver.goliathPaperCore.module.anticheat.flag.FlagManager;
import ch.mcserver.goliathPaperCore.module.anticheat.flag.FlagType;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.io.Serializable;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static ch.mcserver.goliathPaperCore.module.anticheat.data.player.packetdata.DigAction.START_DESTROY_BLOCK;

public class SpawnerProtectionA extends Check {


    private long nextScanAt = 0;

    private long probeStartedAt = 0;

    private Location scannedSpawnerLocation = null;

    private FakePlayerUtil fakePlayerUtil;

    private boolean probeEvaluated;

    private boolean probeResolved;

    public SpawnerProtectionA(PlayerData playerData, FlagManager flagManager, FakePlayerUtil fakePlayerUtil) {
        super(playerData, FlagType.SPAWNER_PROTECTION, flagManager);
        this.fakePlayerUtil = fakePlayerUtil;
    }

    @Override
    public void handle(PacketData event) {
        long now = System.nanoTime();

        if (probeStartedAt != 0 && !probeResolved && now - probeStartedAt > TimeUnit.SECONDS.toNanos(5)) {
            if (!probeEvaluated) {
                buffer = Math.max(0, buffer - 0.5);
            }
            probeResolved = true;
        }

        if (!playerData.isPositionInitialized()) return;

        if (playerData.getWorld() == null) return;


        if (event instanceof DigPacketData dig) {
            if (dig.action() != START_DESTROY_BLOCK) return;
            if (probeStartedAt == 0 || probeResolved) return;
            if (now - probeStartedAt > TimeUnit.SECONDS.toNanos(5)) return;

            Location digLocation =
                    new Location(playerData.getWorld(), dig.blockX(), dig.blockY(), dig.blockZ());

            if (!digLocation.equals(scannedSpawnerLocation)) return;

            probeEvaluated = true;
            probeResolved = true;
            buffer = buffer +  1.75;

            if (buffer >= 2) {
                flag(String.valueOf(buffer));
                buffer = 0;
            }
            return;
        } else if (event instanceof BlockInteractPacketData interact) {
            if (probeStartedAt == 0 || probeResolved) return;
            if (now - probeStartedAt > TimeUnit.SECONDS.toNanos(5)) return;

            Location interactLocation = new Location(playerData.getWorld(), interact.blockX(), interact.blockY(), interact.blockZ());

            if (interactLocation.getBlock().getType() == Material.SPAWNER || interactLocation.getBlock().getType() == Material.ENDER_CHEST) {
                probeEvaluated = true;
                probeResolved = true;
                buffer++;

                if (buffer >= 2) {
                    flag(String.valueOf(buffer));
                    buffer = 0;
                }

            }

            return;
        }

        if (now < nextScanAt) return;

        nextScanAt = now + TimeUnit.SECONDS.toNanos(30);

        if (!playerData.isAfkFor(Duration.ofMinutes(1))) return; //TODO Change AFK - Duration to 5 min

        Location center = new Location(playerData.getWorld(), playerData.getX(), playerData.getY(), playerData.getZ());

        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        World world = center.getWorld();

        if (probeStartedAt != 0 && now - probeStartedAt < TimeUnit.MINUTES.toNanos(1)) return; // TODO SET TO 5 min

        if (scannedSpawnerLocation != null && world.equals(scannedSpawnerLocation.getWorld())
                &&world.isChunkLoaded(scannedSpawnerLocation.getBlockX() >> 4, scannedSpawnerLocation.getBlockZ() >> 4) && scannedSpawnerLocation.distanceSquared(center) <= 25) {
            if (scannedSpawnerLocation.getBlock().getType() == Material.SPAWNER) {
                probeStartedAt = now;
                List< Serializable> result = fakePlayerUtil.spawnFakePlayer("MineProbe", new Location(world, cx, -66, cz, 0, 0), 16, 5, true);
                if (result == null || (Integer) result.get(2) == 0) {
                    probeStartedAt = 0;
                    return;
                }
                probeEvaluated = false;
                probeResolved = false;
                return;
            }

        }
        scannedSpawnerLocation = null;

        for (int x = cx - 5; x <= cx + 5; x++) {
            for (int y = Math.max(world.getMinHeight(), cy - 5); y <= Math.min(world.getMaxHeight() - 1, cy + 5); y++) {
                for (int z = cz - 5; z <= cz + 5; z++) {
                    if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;
                    Block block = world.getBlockAt(x, y, z);

                    if (block.getType() == Material.SPAWNER) {
                        scannedSpawnerLocation = block.getLocation();
                        probeStartedAt = now;
                        List< Serializable> result = fakePlayerUtil.spawnFakePlayer("MineProbe", new Location(world, cx, -66, cz, 0, 0), 16, 5, true);
                        if (result == null || (Integer) result.get(2) == 0) {
                            probeStartedAt = 0;
                            return;
                        }
                        probeEvaluated = false;
                        probeResolved = false;
                        return;
                    }

                }
            }
        }

    }

    @Override
    public Set<PacketTypeCommon> getPacketTypes() {
        return Set.of(PacketType.Play.Client.PLAYER_FLYING, PacketType.Play.Client.PLAYER_POSITION, PacketType.Play.Client.PLAYER_ROTATION,
                PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION, PacketType.Play.Client.PLAYER_DIGGING, PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT);
    }
}
