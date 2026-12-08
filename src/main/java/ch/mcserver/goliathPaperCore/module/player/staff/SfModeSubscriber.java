package ch.mcserver.goliathPaperCore.module.player.staff;

import ch.mcserver.goliathPaperCore.GoliathPaperCore;
import ch.mcserver.goliathPaperCore.common.database.redis.RedisManager;
import ch.mcserver.goliathPaperCore.module.error.ErrorService;
import ch.mcserver.goliathPaperCore.module.nametag.PlayerNametagManager;
import ch.mcserver.goliathPaperCore.module.player.PlayerObject;
import ch.mcserver.goliathPaperCore.module.player.PlayerObjectManager;
import com.google.gson.Gson;
import org.bukkit.Bukkit;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SfModeSubscriber {

    private static final String CHANNEL = "goliath:player:sfmode";

    private final GoliathPaperCore plugin;

    private final RedisManager redisManager;

    private final PlayerObjectManager playerObjectManager;

    private final Gson gson = new Gson();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private volatile JedisPubSub subscriber;

    private ErrorService errorService;


    public SfModeSubscriber(GoliathPaperCore plugin, RedisManager redisManager, PlayerObjectManager playerObjectManager, ErrorService errorService) {
        this.plugin = plugin;
        this.redisManager = redisManager;
        this.playerObjectManager = playerObjectManager;
        this.errorService = errorService;
    }

    public void start() {
        executor.execute(() -> {
            try (Jedis jedis = redisManager.getConnection()) {
                subscriber = new JedisPubSub() {
                    @Override
                    public void onMessage(String channel, String json) {
                        try {
                            SfModeMessage message = gson.fromJson(json, SfModeMessage.class);

                            if (message == null || message.playerUuid() == null) {
                                plugin.getLogger().warning("Invalid SFmode message received.");
                                return;
                            }

                            UUID uuid = message.playerUuid();

                            Bukkit.getScheduler().runTask(plugin, () -> {
                                PlayerObject playerObject = playerObjectManager.getPlayer(uuid);

                                if (playerObject == null) {
                                    return;
                                }


                                playerObject.getPlayerOptions().setSfmode(message.enabled());
                                try {
                                    GoliathPaperCore.getPlayerRepository().updateSfmode(playerObject.getPlayerUuid(), message.enabled());
                                } catch (Exception e) {
                                    errorService.generateErrorLog(playerObject.getPlayerUuid(), playerObject.getUsername(), "Failed to update SFMode", e.toString(), true);
                                }
                            });
                        } catch (Exception exception) {
                            plugin.getLogger().severe("Failed to process SF mode message: " + exception);
                        }
                    }
                };

                jedis.subscribe(subscriber, CHANNEL);
            } catch (Exception exception) {
                if (!executor.isShutdown()) {
                    plugin.getLogger().severe("SFmode subscriber stopped: " + exception);
                }
            }
        });
    }

    public void shutdown() {
        JedisPubSub current = subscriber;

        if (current != null && current.isSubscribed()) {
            current.unsubscribe();
        }

        executor.shutdownNow();
    }
}