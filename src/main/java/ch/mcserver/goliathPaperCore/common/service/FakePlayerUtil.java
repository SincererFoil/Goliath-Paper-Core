package ch.mcserver.goliathPaperCore.common.service;

import ch.mcserver.goliathPaperCore.GoliathPaperCore;
import ch.mcserver.goliathPaperCore.module.error.ErrorService;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.pose.EntityPose;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class FakePlayerUtil {

    private final GoliathPaperCore plugin;

    private String[] FIRST = {"Fire", "Null", "Shadow", "Dady", "Frost", "Lucky", "Night", "Pixel", "Ghost", "Blue"};

    private String[] LAST = {"phil", "ingrat", "Wombo", "Craft", "Wolf", "Combo", "Miner", "Blade", "Fox", "Stone"};

    public FakePlayerUtil(GoliathPaperCore plugin) {
        this.plugin = plugin;
    }

    public String generateFakeUsername() {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        String first = FIRST[random.nextInt(FIRST.length)];
        String last = LAST[random.nextInt(LAST.length)];
        int number = random.nextInt(101);

        return  first + last + number;
    }

    public List<Serializable> spawnFakePlayer(String name, Location location, int range, int duration, boolean isSneaking) {

        if (duration < 1) {
            return null;
        }

        double rangeSquared = (double) range * range;

        com.github.retrooper.packetevents.protocol.world.Location packetLocation = new com.github.retrooper.packetevents.protocol.world.Location(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());

        UUID sourceUuid = UUID.randomUUID();

        List<User> viewers = new ArrayList<>();

        int entityId = SpigotReflectionUtil.generateEntityId();

        int viewerCount = 0;

        if (name == null) {
            return null;
        }

        UserProfile userProfile = new UserProfile(sourceUuid, name);


        for (Player viewer : location.getWorld().getPlayers()) {
            Location viewerLocation = viewer.getLocation();

            double dx = viewerLocation.getX() - location.getX();
            double dz = viewerLocation.getZ() - location.getZ();

            if (dx * dx + dz * dz > rangeSquared) {
                continue;
            }

            User user = PacketEvents.getAPI().getPlayerManager().getUser(viewer);

            if (user == null) {
                continue;
            }


            WrapperPlayServerPlayerInfoUpdate playerInfoUpdatePacket =
                    new WrapperPlayServerPlayerInfoUpdate(WrapperPlayServerPlayerInfoUpdate.Action.ADD_PLAYER, new WrapperPlayServerPlayerInfoUpdate.PlayerInfo(userProfile));

            user.sendPacket(playerInfoUpdatePacket);

            WrapperPlayServerSpawnEntity spawnEntityPacket = new WrapperPlayServerSpawnEntity(entityId, sourceUuid, EntityTypes.PLAYER, packetLocation, packetLocation.getYaw(), 0, null);

            user.sendPacket(spawnEntityPacket);

            if (isSneaking) {
                List<EntityData<?>> metadata = List.of(new EntityData<>(0, EntityDataTypes.BYTE, (byte) 0x02), new EntityData<>(6, EntityDataTypes.ENTITY_POSE, EntityPose.CROUCHING));

                WrapperPlayServerEntityMetadata metadataPacket = new WrapperPlayServerEntityMetadata(entityId, metadata);

                user.sendPacket(metadataPacket);
            }

            viewers.add(user);

            viewerCount++;

        }

        destroyFakePlayer(entityId, sourceUuid, viewers, duration);
        return List.of(sourceUuid, entityId, viewerCount, name);
    }


    private void destroyFakePlayer(int entityId, UUID fakePlayerUuid, List<User> viewers, int duration) {
        Bukkit.getScheduler().runTaskLater(plugin, task -> {

            WrapperPlayServerPlayerInfoRemove removePacket =
                    new WrapperPlayServerPlayerInfoRemove(fakePlayerUuid);

            WrapperPlayServerDestroyEntities destroyPacket =
                    new WrapperPlayServerDestroyEntities(entityId);

            for (User user : viewers) {
                user.sendPacket(destroyPacket);
                user.sendPacket(removePacket);
            }
        }, duration * 20L);
    }


}
