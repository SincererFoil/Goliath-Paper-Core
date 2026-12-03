package ch.mcserver.goliathPaperCore.module.error;

import ch.mcserver.goliathPaperCore.GoliathPaperCore;
import ch.mcserver.goliathPaperCore.common.database.mongodb.ErrorLogRepository;
import ch.mcserver.goliathPaperCore.common.database.redis.RedisManager;
import com.google.gson.Gson;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

import java.util.UUID;
import java.util.logging.Level;

public class ErrorService {

    private final ErrorLogRepository repository;

    private final RedisManager redisManager;

    private final Gson gson = new Gson();

    private final String CHANNEL = "goliath:player:kick";

    public ErrorService(ErrorLogRepository repository, RedisManager redisManager) {
        this.repository = repository;
        this.redisManager = redisManager;
    }

    public void generateErrorLog(UUID playerUuid, String username, String message, String exception, boolean kick) {

        String errorCode = UUID.randomUUID().toString().substring(24, 36);

        long createdAt = System.currentTimeMillis();

        try {

            repository.save(playerUuid.toString(), username, message, exception, errorCode, createdAt);

        } catch (Exception e) {

            GoliathPaperCore.getInstance().getLogger().log(Level.WARNING, "Error log could not be saved. Code: " + errorCode, e);

            GoliathPaperCore.getInstance().getLogger().log(Level.WARNING, "Original error: " + message + " — " + exception);

        }

        if (kick) {
            Component reason = Component.text("We don't know what happened here. You should make a ticket #" + errorCode, NamedTextColor.WHITE);

            String reasonJson = GsonComponentSerializer.gson().serialize(reason);


            KickMessage kickMessage = new KickMessage(playerUuid, reasonJson);

            redisManager.publish(CHANNEL, gson.toJson(kickMessage));
        }

    }
}
