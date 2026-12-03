package ch.mcserver.goliathPaperCore.module.history.snapshot;

import ch.mcserver.goliathPaperCore.GoliathPaperCore;
import ch.mcserver.goliathPaperCore.module.player.PlayerObjectManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

import static ch.mcserver.goliathPaperCore.module.enderchest.PlayerEnderchestRepository.toBase64;

public class HistorySnapshot {

    private final PlayerInventorySnapshotRepository repository;

    public HistorySnapshot(PlayerInventorySnapshotRepository repository) {
        this.repository = repository;
    }

    public void createSnapshot(Player player, UUID historyId, String type) {
        UUID playerUuid = player.getUniqueId();

        String inventory = toBase64(player.getInventory().getContents());
        String armor = toBase64(player.getInventory().getArmorContents());
        String offhand = toBase64(new ItemStack[]{player.getInventory().getItemInOffHand()});

        repository.createInventorySnapshot(playerUuid, historyId, inventory, armor, offhand);
    }
}
