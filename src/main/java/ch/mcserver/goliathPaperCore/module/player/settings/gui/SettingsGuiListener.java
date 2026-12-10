package ch.mcserver.goliathPaperCore.module.player.settings.gui;

import ch.mcserver.goliathPaperCore.module.player.PlayerObject;
import ch.mcserver.goliathPaperCore.module.player.PlayerObjectManager;
import ch.mcserver.goliathPaperCore.module.player.settings.PlayerSettingsService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public class SettingsGuiListener implements Listener {

    private final PlayerSettingsService playerSettingsService;
    private final PlayerObjectManager playerObjectManager;

    public SettingsGuiListener(PlayerSettingsService playerSettingsService, PlayerObjectManager playerObjectManager) {
        this.playerSettingsService = playerSettingsService;
        this.playerObjectManager = playerObjectManager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inventory = event.getView().getTopInventory();

        if (!(inventory.getHolder() instanceof SettingsHolder holder)) return;

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!holder.getOwner().equals(player.getUniqueId())) return;

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= inventory.getSize()) return;

        PlayerObject playerObject = playerObjectManager.getPlayer(player.getUniqueId());
        if (playerObject == null) {
            player.closeInventory();
            return;
        }

        switch (slot) {
            case 0 -> playerSettingsService.setPublicChat(playerObject);
            case 1 -> playerSettingsService.setPrivateMessages(playerObject);
            case 2 -> playerSettingsService.setServerChatMessages(playerObject);
            case 3 -> playerSettingsService.setServerHotbarMessages(playerObject);
            case 4 -> playerSettingsService.setDeathMessages(playerObject);
            case 5 -> playerSettingsService.setAdvancementMessages(playerObject);
            case 6 -> playerSettingsService.setJoinLeaveMessages(playerObject);

            case 9 -> playerSettingsService.setPaymentAlerts(playerObject);
            case 10 -> playerSettingsService.setTeleportAlerts(playerObject);
            case 11 -> playerSettingsService.setBountyAlerts(playerObject);
            case 12 -> playerSettingsService.setAuctionAlerts(playerObject);
            case 13 -> playerSettingsService.setOrderAlerts(playerObject);
            case 14 -> playerSettingsService.setServerSounds(playerObject);
            case 15 -> playerSettingsService.setFollowAlerts(playerObject);

            case 18 -> playerSettingsService.setFastCrystals(playerObject);
            case 19 -> playerSettingsService.setTotemParticles(playerObject);
            case 20 -> playerSettingsService.setExplosionParticles(playerObject);
            case 21 -> playerSettingsService.setExplosionSounds(playerObject);
            case 22 -> playerSettingsService.setCombatTimer(playerObject);
            case 23 -> playerSettingsService.setDisplayDonutPlus(playerObject);
            case 24 -> playerSettingsService.setDisplayMoneyNametags(playerObject);
            case 25 -> playerSettingsService.setDisplayItemWorthLore(playerObject);
            case 26 -> playerSettingsService.setTeleportConfirmMenus(playerObject);

            case 27 -> playerSettingsService.setTeleportRequests(playerObject);
            case 28 -> playerSettingsService.setTeleportHereRequests(playerObject);
            case 29 -> playerSettingsService.setAllowPayments(playerObject);
            case 30 -> playerSettingsService.setRandomizedCoords(playerObject);
            case 31 -> playerSettingsService.setPrivateTransactions(playerObject);

            case 36 -> playerSettingsService.setScoreboard(playerObject);
            case 37 -> playerSettingsService.setShowMoney(playerObject);
            case 38 -> playerSettingsService.setShowShards(playerObject);
            case 39 -> playerSettingsService.setShowKills(playerObject);
            case 40 -> playerSettingsService.setShowDeaths(playerObject);
            case 41 -> playerSettingsService.setShowPlaytime(playerObject);

            case 45 -> playerSettingsService.setAuctionQuickBuy(playerObject);
            case 46 -> playerSettingsService.setAuctionQuickSell(playerObject);
            case 47 -> playerSettingsService.setMobSpawns(playerObject);
            case 48 -> playerSettingsService.setPhantomSpawns(playerObject);
            case 49 -> playerSettingsService.setNightVision(playerObject);
            case 50 -> playerSettingsService.setDestroyPearlOnDeath(playerObject);

            default -> {
                return;
            }
        }

        playerSettingsService.refreshSettingsGui(player, inventory);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof SettingsHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof SettingsHolder holder)) return;
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!holder.getOwner().equals(player.getUniqueId())) return;

        PlayerObject playerObject = playerObjectManager.getPlayer(player.getUniqueId());
        if (playerObject != null) {
            playerSettingsService.saveIfDirty(playerObject);
        }
    }
}