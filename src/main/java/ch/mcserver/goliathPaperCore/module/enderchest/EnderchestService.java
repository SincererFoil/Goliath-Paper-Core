package ch.mcserver.goliathPaperCore.module.enderchest;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class EnderchestService {

    public final Map<UUID, Inventory> openInventories = new HashMap<>();
    private final Set<UUID> reopening = new HashSet<>();
    private final PlayerEnderchestRepository enderchestRepository;

    public EnderchestService(PlayerEnderchestRepository enderchestRepository) {
        this.enderchestRepository = enderchestRepository;
    }

    public void openEnderchest(Player player) {
        UUID uuid = player.getUniqueId();
        Inventory existing = openInventories.get(uuid);

        if (existing != null) {
            reopening.add(uuid);
            try {
                player.openInventory(existing);
            } finally {
                reopening.remove(uuid);
            }
            return;
        }

        if (!enderchestRepository.playerEnderchestExists(uuid)) {
            enderchestRepository.createEnderchest(uuid);
        }

        Inventory inventory = Bukkit.createInventory(
                new EnderchestHolder(uuid),
                54,
                "Ender Chest"
        );

        ItemStack[] itemsInEnderChest = enderchestRepository.loadEnderchest(uuid);
        inventory.setContents(itemsInEnderChest);

        openInventories.put(uuid, inventory);
        player.openInventory(inventory);
    }

    public boolean isReopening(UUID uuid) {
        return reopening.contains(uuid);
    }

    public void removeOpenInventory(UUID uuid) {
        openInventories.remove(uuid);
    }

    public void saveAllOpenEnderchests() {
        for (Map.Entry<UUID, Inventory> entry : openInventories.entrySet()) {
            enderchestRepository.saveEnderchest(
                    entry.getKey(),
                    entry.getValue().getContents()
            );
        }

        openInventories.clear();
        reopening.clear();
    }
}