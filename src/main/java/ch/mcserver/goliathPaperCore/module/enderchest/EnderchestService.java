package ch.mcserver.goliathPaperCore.module.enderchest;

import ch.mcserver.goliathPaperCore.module.error.ErrorService;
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

    private ErrorService errorService;

    public EnderchestService(PlayerEnderchestRepository enderchestRepository, ErrorService errorService) {
        this.enderchestRepository = enderchestRepository;
        this.errorService = errorService;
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

        try {
            if (!enderchestRepository.playerEnderchestExists(uuid)) {
                try {
                    enderchestRepository.createEnderchest(uuid);
                } catch (Exception e) {
                    errorService.generateErrorLog(uuid, player.getName(), "Failed to create EnderChest", e.toString(), true);
                    return;
                }
            }
        } catch (Exception e) {
            errorService.generateErrorLog(uuid, player.getName(), "Failed to check if a EnderChest exists", e.toString(), true);
            return;
        }



        Inventory inventory = Bukkit.createInventory(new EnderchestHolder(uuid), 54, "Ender Chest");
        try {
            ItemStack[] itemsInEnderChest = enderchestRepository.loadEnderchest(uuid);
            inventory.setContents(itemsInEnderChest);
        } catch (Exception e) {
            errorService.generateErrorLog(uuid, player.getName(), "Failed to load EnderChest", e.toString(), true);
            return;
        }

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
            try {
                enderchestRepository.saveEnderchest(entry.getKey(), entry.getValue().getContents());
            } catch (Exception e) {
                errorService.generateErrorLog(entry.getKey(), "null", "Failed to save EnderChest", e.toString(), true);
                return;
            }
        }

        openInventories.clear();
        reopening.clear();
    }
}