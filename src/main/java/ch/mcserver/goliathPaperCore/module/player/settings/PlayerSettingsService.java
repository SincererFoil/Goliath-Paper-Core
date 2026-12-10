package ch.mcserver.goliathPaperCore.module.player.settings;

import ch.mcserver.goliathPaperCore.module.error.ErrorService;
import ch.mcserver.goliathPaperCore.common.database.mysql.PlayerSettingsRepository;
import ch.mcserver.goliathPaperCore.module.player.PlayerObject;
import ch.mcserver.goliathPaperCore.module.player.PlayerObjectManager;
import ch.mcserver.goliathPaperCore.module.player.settings.gui.SettingsHolder;
import io.papermc.paper.dialog.Dialog;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.awt.*;
import java.util.List;

public class PlayerSettingsService {

    private ErrorService errorService;

    private final PlayerSettingsRepository playerSettingsRepository;

    private PlayerObjectManager playerObjectManager;

    public PlayerSettingsService(ErrorService errorService, PlayerSettingsRepository playerSettingsRepository, PlayerObjectManager playerObjectManager) {
        this.errorService = errorService;
        this.playerSettingsRepository = playerSettingsRepository;
        this.playerObjectManager = playerObjectManager;
    }


    public void showSettingsGui(Player player) {
        Inventory inventory = Bukkit.createInventory(new SettingsHolder(player.getUniqueId()), 54, "Settings");

        PlayerObject playerObject = playerObjectManager.getPlayer(player.getUniqueId());

        if (playerObject == null) {
            errorService.generateErrorLog(player.getUniqueId(), player.getName(), "Failed to load Player Object", "playerObjectManager.getPlayer() returned null", true);
            return;
        }

        PlayerSettings playerSettings = playerObject.getPlayerSettings();
        refreshSettingsGui(player, inventory);

        player.openInventory(inventory);
    }

    public void refreshSettingsGui(Player player, Inventory inventory) {
        PlayerObject playerObject =
                playerObjectManager.getPlayer(player.getUniqueId());

        if (playerObject == null) return;

        PlayerSettings playerSettings = playerObject.getPlayerSettings();

        addSetting(inventory, 0, Material.OAK_SIGN, "Public Chat", status(playerSettings.isPublicChat()));
        addSetting(inventory, 1, Material.DARK_OAK_SIGN, "Private Messages", playerSettings.getPrivateMessages().getDisplayName());
        addSetting(inventory, 2, Material.WARPED_SIGN, "Server Chat Messages", status(playerSettings.isServerChatMessages()));
        addSetting(inventory, 3, Material.CRIMSON_SIGN, "Server Hotbar Messages", status(playerSettings.isServerHotbarMessages()));
        addSetting(inventory, 4, Material.SPRUCE_SIGN, "Death Messages", playerSettings.getDeathMessages().getDisplayName());
        addSetting(inventory, 5, Material.BIRCH_SIGN, "Advancement Messages", playerSettings.getAdvancementMessages().getDisplayName());
        addSetting(inventory, 6, Material.JUNGLE_SIGN, "Join/Leave Messages", playerSettings.getJoinLeaveMessages().getDisplayName());

        addSetting(inventory, 9, Material.GOLD_NUGGET, "Pay Alerts", status(playerSettings.isPaymentAlerts()));
        addSetting(inventory, 10, Material.ENDER_PEARL, "Teleport Alerts", status(playerSettings.isTeleportAlerts()));
        addSetting(inventory, 11, Material.BAMBOO_SIGN, "Bounty Alerts", status(playerSettings.isBountyAlerts()));
        addSetting(inventory, 12, Material.ACACIA_SIGN, "Auction Alerts", status(playerSettings.isAuctionAlerts()));
        addSetting(inventory, 13, Material.MAP, "Order Alerts", status(playerSettings.isOrderAlerts()));
        addSetting(inventory, 14, Material.NOTE_BLOCK, "Server Sounds", status(playerSettings.isServerSounds()));
        addSetting(inventory, 15, Material.PLAYER_HEAD, "Follow Alerts", status(playerSettings.isFollowAlerts()));

        addSetting(inventory, 18, Material.END_CRYSTAL, "Fast Crystal", status(playerSettings.isFastCrystals()));
        addSetting(inventory, 19, Material.TOTEM_OF_UNDYING, "Totem Particles", status(playerSettings.isTotemParticles()));
        addSetting(inventory, 20, Material.TNT, "Explosion Particles", status(playerSettings.isExplosionParticles()));
        addSetting(inventory, 21, Material.GOAT_HORN, "Explosion Sounds", status(playerSettings.isExplosionSounds()));
        addSetting(inventory, 22, Material.DIAMOND_SWORD, "Combat Timer", status(playerSettings.isCombatTimer()));
        addSetting(inventory, 23, Material.FEATHER, "Display Donut+", status(playerSettings.isDisplayDonutPlus()));
        addSetting(inventory, 24, Material.NAME_TAG, "Money Nametags", status(playerSettings.isDisplayMoneyNametags()));
        addSetting(inventory, 25, Material.DIAMOND, "Item Worth Lore", status(playerSettings.isDisplayItemWorthLore()));
        addSetting(inventory, 26, Material.COMPASS, "Teleport Confirm Menus", status(playerSettings.isTeleportConfirmMenus()));

        addSetting(inventory, 27, Material.ENDER_PEARL, "Teleport Requests", playerSettings.getTeleportRequests().getDisplayName());
        addSetting(inventory, 28, Material.ENDER_EYE, "Teleport-Here Requests", playerSettings.getTeleportHereRequests().getDisplayName());
        addSetting(inventory, 29, Material.EMERALD, "Allow Payments", playerSettings.getAllowPayments().getDisplayName());
        addSetting(inventory, 30, Material.NETHERITE_INGOT, "Randomized Coords", status(playerSettings.isRandomizedCoords()));
        addSetting(inventory, 31, Material.PAPER, "Private Transactions", status(playerSettings.isPrivateTransactions()));

        addSetting(inventory, 36, Material.LECTERN, "Scoreboard", status(playerSettings.isScoreboard()));
        addSetting(inventory, 37, Material.GOLD_INGOT, "Show Money", status(playerSettings.isScoreboard()));
        addSetting(inventory, 38, Material.AMETHYST_SHARD, "Show Shards", status(playerSettings.isScoreboard()));
        addSetting(inventory, 39, Material.IRON_SWORD, "Show Kills", status(playerSettings.isScoreboard()));
        addSetting(inventory, 39, Material.SKELETON_SKULL, "Show Deaths", status(playerSettings.isScoreboard()));
        addSetting(inventory, 39, Material.CLOCK, "Show Playtime", status(playerSettings.isScoreboard()));

        addSetting(inventory, 45, Material.GOLD_INGOT, "Auction Quick Buy", status(playerSettings.isAuctionQuickBuy()));
        addSetting(inventory, 46, Material.GOLD_BLOCK, "Auction Quick Sell", status(playerSettings.isAuctionQuickSell()));
        addSetting(inventory, 47, Material.ZOMBIE_HEAD, "Mob Spawns", status(playerSettings.isMobSpawns()));
        addSetting(inventory, 48, Material.PHANTOM_MEMBRANE, "Phantom Spawning", status(playerSettings.isPhantomSpawns()));
        addSetting(inventory, 49, Material.GOLDEN_CARROT, "Night Vision", status(playerSettings.isNightVision()));
        addSetting(inventory, 50, Material.PAPER, "Destroy Pearl on Death", status(playerSettings.isDestroyPearlOnDeath()));

    }


    private Component status(boolean enabled) {
        return enabled ? Component.text("ON", NamedTextColor.GREEN) : Component.text("OFF", NamedTextColor.RED);
    }

    private void addSetting(Inventory inventory, int slot, Material material, String name, Component value) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(name + ": ", NamedTextColor.WHITE).append(value).decoration(TextDecoration.ITALIC, false));

        meta.lore(List.of(Component.text("Click to change", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)));

        item.setItemMeta(meta);
        inventory.setItem(slot, item);
    }

    public void saveIfDirty(PlayerObject playerObject) {
        PlayerSettings settings = playerObject.getPlayerSettings();
        if (!settings.isDirty()) return;

        try {
            playerSettingsRepository.saveSettings(settings);
            settings.clearDirty();
        } catch (Exception e) {
            errorService.generateErrorLog(playerObject.getPlayerUuid(), playerObject.getUsername(), "Failed to Save player settings", e.toString(), true);
        }
    }
    
    public boolean setDestroyPearlOnDeath(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isDestroyPearlOnDeath();
        playerObject.getPlayerSettings().setDestroyPearlOnDeath(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setNightVision(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isNightVision();
        playerObject.getPlayerSettings().setNightVision(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setPhantomSpawns(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isPhantomSpawns();
        playerObject.getPlayerSettings().setPhantomSpawns(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setMobSpawns(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isMobSpawns();
        playerObject.getPlayerSettings().setMobSpawns(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setAuctionQuickSell(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isAuctionQuickSell();
        playerObject.getPlayerSettings().setAuctionQuickSell(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setAuctionQuickBuy(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isAuctionQuickBuy();
        playerObject.getPlayerSettings().setAuctionQuickBuy(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setShowPlaytime(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isShowPlaytime();
        playerObject.getPlayerSettings().setShowPlaytime(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setShowDeaths(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isShowDeaths();
        playerObject.getPlayerSettings().setShowDeaths(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setShowKills(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isShowKills();
        playerObject.getPlayerSettings().setShowKills(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setShowShards(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isShowShards();
        playerObject.getPlayerSettings().setShowShards(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setShowMoney(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isShowMoney();
        playerObject.getPlayerSettings().setShowMoney(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setScoreboard(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isScoreboard();
        playerObject.getPlayerSettings().setScoreboard(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setPrivateTransactions(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isPrivateTransactions();
        playerObject.getPlayerSettings().setPrivateTransactions(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setRandomizedCoords(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isRandomizedCoords();
        playerObject.getPlayerSettings().setRandomizedCoords(result);
        markDirty(playerObject);
        return result;
    }

    public Audience setAllowPayments(PlayerObject playerObject) {
        Audience audience = playerObject.getPlayerSettings().getAllowPayments();
        Audience newAudience = next(audience);
        playerObject.getPlayerSettings().setAllowPayments(newAudience);
        markDirty(playerObject);
        return newAudience;
    }

    public Audience setTeleportHereRequests(PlayerObject playerObject) {
        Audience audience = playerObject.getPlayerSettings().getTeleportHereRequests();
        Audience newAudience = next(audience);
        playerObject.getPlayerSettings().setTeleportHereRequests(newAudience);
        markDirty(playerObject);
        return newAudience;
    }

    public Audience setTeleportRequests(PlayerObject playerObject) {
        Audience audience = playerObject.getPlayerSettings().getTeleportRequests();
        Audience newAudience = next(audience);
        playerObject.getPlayerSettings().setTeleportRequests(newAudience);
        markDirty(playerObject);
        return newAudience;
    }

    public boolean setTeleportConfirmMenus(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isTeleportConfirmMenus();
        playerObject.getPlayerSettings().setTeleportConfirmMenus(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setDisplayItemWorthLore(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isDisplayItemWorthLore();
        playerObject.getPlayerSettings().setDisplayItemWorthLore(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setDisplayMoneyNametags(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isDisplayMoneyNametags();
        playerObject.getPlayerSettings().setDisplayMoneyNametags(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setDisplayDonutPlus(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isDisplayDonutPlus();
        playerObject.getPlayerSettings().setDisplayDonutPlus(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setCombatTimer(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isCombatTimer();
        playerObject.getPlayerSettings().setCombatTimer(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setExplosionSounds(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isExplosionSounds();
        playerObject.getPlayerSettings().setExplosionSounds(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setExplosionParticles(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isExplosionParticles();
        playerObject.getPlayerSettings().setExplosionParticles(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setTotemParticles(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isTotemParticles();
        playerObject.getPlayerSettings().setTotemParticles(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setFastCrystals(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isFastCrystals();
        playerObject.getPlayerSettings().setFastCrystals(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setFollowAlerts(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isFollowAlerts();
        playerObject.getPlayerSettings().setFollowAlerts(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setServerSounds(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isServerSounds();
        playerObject.getPlayerSettings().setServerSounds(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setOrderAlerts(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isOrderAlerts();
        playerObject.getPlayerSettings().setOrderAlerts(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setAuctionAlerts(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isAuctionAlerts();
        playerObject.getPlayerSettings().setAuctionAlerts(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setBountyAlerts(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isBountyAlerts();
        playerObject.getPlayerSettings().setBountyAlerts(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setTeleportAlerts(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isTeleportAlerts();
        playerObject.getPlayerSettings().setTeleportAlerts(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setPaymentAlerts(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isPaymentAlerts();
        playerObject.getPlayerSettings().setPaymentAlerts(result);
        markDirty(playerObject);
        return result;
    }

    public LimitedAudience setJoinLeaveMessages(PlayerObject playerObject) {
        LimitedAudience audience = playerObject.getPlayerSettings().getJoinLeaveMessages();
        LimitedAudience newAudience = next(audience);
        playerObject.getPlayerSettings().setJoinLeaveMessages(newAudience);
        markDirty(playerObject);
        return newAudience;
    }

    public LimitedAudience setAdvancementMessages(PlayerObject playerObject) {
        LimitedAudience audience = playerObject.getPlayerSettings().getAdvancementMessages();
        LimitedAudience newAudience = next(audience);
        playerObject.getPlayerSettings().setAdvancementMessages(newAudience);
        markDirty(playerObject);
        return newAudience;
    }

    public LimitedAudience setDeathMessages(PlayerObject playerObject) {
        LimitedAudience audience = playerObject.getPlayerSettings().getDeathMessages();
        LimitedAudience newAudience = next(audience);
        playerObject.getPlayerSettings().setDeathMessages(newAudience);
        markDirty(playerObject);
        return newAudience;
    }

    public boolean setServerHotbarMessages(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isServerHotbarMessages();
        playerObject.getPlayerSettings().setServerHotbarMessages(result);
        markDirty(playerObject);
        return result;
    }

    public boolean setServerChatMessages(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isServerChatMessages();
        playerObject.getPlayerSettings().setServerChatMessages(result);
        markDirty(playerObject);
        return result;
    }

    public Audience setPrivateMessages(PlayerObject playerObject) {
        Audience audience = playerObject.getPlayerSettings().getPrivateMessages();
        Audience newAudience = next(audience);
        playerObject.getPlayerSettings().setPrivateMessages(newAudience);
        markDirty(playerObject);
        return newAudience;
    }

    public boolean setPublicChat(PlayerObject playerObject) {
        boolean result = !playerObject.getPlayerSettings().isPublicChat();
        playerObject.getPlayerSettings().setPublicChat(result);
        markDirty(playerObject);
        return result;
    }

    private Audience next(Audience audience) {
        return switch (audience) {
            case EVERYONE -> Audience.FRIENDS_AND_FOLLOWED;
            case FRIENDS_AND_FOLLOWED -> Audience.OFF;
            case OFF -> Audience.EVERYONE;
        };
    }

    private LimitedAudience next(LimitedAudience audience) {
        return audience == LimitedAudience.OFF ? LimitedAudience.FRIENDS_AND_FOLLOWED : LimitedAudience.OFF;
    }

    public void markDirty(PlayerObject playerObject) {
        if (!playerObject.getPlayerSettings().isDirty()) {
            playerObject.getPlayerSettings().markDirty();
        }
    }
}
