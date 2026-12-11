package ch.mcserver.goliathPaperCore.module.spawnplayer;

import ch.mcserver.goliathPaperCore.common.service.FakePlayerUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

public class SpawnPlayerCommand implements CommandExecutor {

    private FakePlayerUtil fakePlayerUtil;

    public  SpawnPlayerCommand(FakePlayerUtil fakePlayerUtil) {
        this.fakePlayerUtil = fakePlayerUtil;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {

        if (!(sender instanceof Player player)) return false;

        List<Serializable> result = fakePlayerUtil.spawnFakePlayer(fakePlayerUtil.generateFakeUsername(), player.getLocation(), 32, 5, true);


        if (result == null || result.size() != 4 || !(result.get(0) instanceof UUID packetUuid) || !(result.get(1) instanceof Integer entityId) || !(result.get(2) instanceof Integer viewerCount) || !(result.get(3) instanceof String username)) {

            player.sendMessage(Component.text("Failed to spawn Entity", NamedTextColor.RED));

         player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_AMBIENT, 1.0f, 1.0f);
         return false;
        }

        TextComponent resultText = Component.text("spawnplayer spawned " + username, NamedTextColor.WHITE)
                .appendNewline()
                .append(Component.text(" source=" + player.getUniqueId(), NamedTextColor.WHITE)
                .appendNewline()
                .append(Component.text(" packet=" + packetUuid, NamedTextColor.WHITE))
                .appendNewline()
                .append(Component.text(" entity=" + entityId + " viewers=" + viewerCount, NamedTextColor.WHITE)));

        player.sendMessage(resultText);
        return true;
    }
}
