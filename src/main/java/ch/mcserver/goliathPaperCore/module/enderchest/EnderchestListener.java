package ch.mcserver.goliathPaperCore.module.enderchest;

import ch.mcserver.goliathPaperCore.module.error.ErrorService;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.EnderChest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

import static ch.mcserver.goliathPaperCore.module.enderchest.EnderchestHolder.openedEnderChests;

public class EnderchestListener implements Listener {

    private final EnderchestService enderchestService;
    private final PlayerEnderchestRepository enderchestRepository;
    private ErrorService errorService;

    public EnderchestListener(EnderchestService enderchestService, PlayerEnderchestRepository enderchestRepository, ErrorService errorService) {
        this.enderchestService = enderchestService;
        this.enderchestRepository = enderchestRepository;
        this.errorService = errorService;
    }

    @EventHandler
    public void onEnderChestOpen(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        Player player = event.getPlayer();

        if (block == null) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (block.getType() != Material.ENDER_CHEST) {
            return;
        }

        if (player.isSneaking()) {
            ItemStack itemInHand = event.getItem();
            if (itemInHand != null && itemInHand.getType().isBlock()) {
                return;
            }
            event.setCancelled(true);
            return;
        }

        if (block.getState() instanceof EnderChest enderChest) {
            openedEnderChests.put(player.getUniqueId(), enderChest);
            enderChest.open();
        }

        event.setCancelled(true);
        player.playSound(block.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 0.5f, 1.0f);
        enderchestService.openEnderchest(player);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof EnderchestHolder holder)) {
            return;
        }

        UUID uuid = holder.getOwner();

        if (enderchestService.isReopening(uuid)) {
            return;
        }

        if (enderchestService.openInventories.get(uuid) != event.getInventory()) {
            return;
        }

        try {
            enderchestRepository.saveEnderchest(uuid, event.getInventory().getContents());
        } catch (Exception e) {
            errorService.generateErrorLog(uuid, event.getPlayer().getName(), "Failed to save EnderChest", e.toString(), true);
            return;
        }


        EnderChest chest = openedEnderChests.remove(uuid);
        if (chest != null) {
            chest.close();
            event.getPlayer().getWorld().playSound(event.getPlayer().getLocation(), Sound.BLOCK_ENDER_CHEST_CLOSE, 0.5f, 1.0f);
        }
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        Inventory inventory = enderchestService.openInventories.get(uuid);

        if (inventory == null) {
            return;
        }


        try {
            enderchestRepository.saveEnderchest(uuid, inventory.getContents());

        } catch (Exception e) {
            errorService.generateErrorLog(uuid, event.getPlayer().getName(), "Failed to save EnderChest", e.toString(), true);
            return;
        }

        enderchestService.removeOpenInventory(uuid);

        EnderChest chest = openedEnderChests.remove(uuid);
        if (chest != null) {
            chest.close();
        }
    }
}