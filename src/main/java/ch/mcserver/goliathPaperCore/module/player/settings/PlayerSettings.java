package ch.mcserver.goliathPaperCore.module.player.settings;

import org.checkerframework.checker.units.qual.Luminance;

import java.util.UUID;

public class PlayerSettings {

    private final UUID playerUuid;

    private boolean publicChat;

    private Audience privateMessages;

    private boolean serverChatMessages;

    private boolean serverHotbarMessages;

    private LimitedAudience deathMessages;

    private LimitedAudience advancementMessages;

    private LimitedAudience joinLeaveMessages;


    private boolean paymentAlerts;

    private boolean teleportAlerts;

    private boolean bountyAlerts;

    private boolean auctionAlerts;

    private boolean orderAlerts;

    private boolean serverSounds;

    private boolean followAlerts;


    private boolean fastCrystals;

    private boolean totemParticles;

    private boolean explosionParticles;

    private boolean explosionSounds;

    private boolean combatTimer;

    private boolean displayDonutPlus;

    private boolean displayMoneyNametags;

    private boolean displayItemWorthLore;

    private boolean teleportConfirmMenus;


    private Audience teleportRequests;

    private Audience teleportHereRequests;

    private Audience allowPayments;

    private boolean randomizedCoords;

    private boolean privateTransactions;


    private boolean scoreboard;

    private boolean showMoney;

    private boolean showShards;

    private boolean showKills;

    private boolean showDeaths;

    private boolean showPlaytime;


    private boolean auctionQuickBuy;

    private boolean auctionQuickSell;

    private boolean mobSpawns;

    private boolean phantomSpawns;

    private boolean nightVision;

    private boolean destroyPearlOnDeath;

    private boolean dirty;

    public PlayerSettings(UUID playerUuid, boolean publicChat, Audience privateMessages, boolean serverChatMessages, boolean serverHotbarMessages, LimitedAudience deathMessages, LimitedAudience advancementMessages, LimitedAudience joinLeaveMessages, boolean paymentAlerts, boolean teleportAlerts, boolean bountyAlerts, boolean auctionAlerts, boolean orderAlerts, boolean serverSounds, boolean followAlerts, boolean fastCrystals, boolean totemParticles, boolean explosionParticles, boolean explosionSounds, boolean combatTimer, boolean displayDonutPlus, boolean displayMoneyNametags, boolean displayItemWorthLore, boolean teleportConfirmMenus, Audience teleportRequests, Audience teleportHereRequests, Audience allowPayments, boolean randomizedCoords, boolean privateTransactions, boolean scoreboard, boolean showMoney, boolean showShards, boolean showKills, boolean showDeaths, boolean showPlaytime, boolean auctionQuickBuy, boolean auctionQuickSell, boolean mobSpawns, boolean phantomSpawns, boolean nightVision, boolean destroyPearlOnDeath) {
        this.playerUuid = playerUuid;
        this.publicChat = publicChat;
        this.privateMessages = privateMessages;
        this.serverChatMessages = serverChatMessages;
        this.serverHotbarMessages = serverHotbarMessages;
        this.deathMessages = deathMessages;
        this.advancementMessages = advancementMessages;
        this.joinLeaveMessages = joinLeaveMessages;
        this.paymentAlerts = paymentAlerts;
        this.teleportAlerts = teleportAlerts;
        this.bountyAlerts = bountyAlerts;
        this.auctionAlerts = auctionAlerts;
        this.orderAlerts = orderAlerts;
        this.serverSounds = serverSounds;
        this.followAlerts = followAlerts;
        this.fastCrystals = fastCrystals;
        this.totemParticles = totemParticles;
        this.explosionParticles = explosionParticles;
        this.explosionSounds = explosionSounds;
        this.combatTimer = combatTimer;
        this.displayDonutPlus = displayDonutPlus;
        this.displayMoneyNametags = displayMoneyNametags;
        this.displayItemWorthLore = displayItemWorthLore;
        this.teleportConfirmMenus = teleportConfirmMenus;
        this.teleportRequests = teleportRequests;
        this.teleportHereRequests = teleportHereRequests;
        this.allowPayments = allowPayments;
        this.randomizedCoords = randomizedCoords;
        this.privateTransactions = privateTransactions;
        this.scoreboard = scoreboard;
        this.showMoney = showMoney;
        this.showShards = showShards;
        this.showKills = showKills;
        this.showDeaths = showDeaths;
        this.showPlaytime = showPlaytime;
        this.auctionQuickBuy = auctionQuickBuy;
        this.auctionQuickSell = auctionQuickSell;
        this.mobSpawns = mobSpawns;
        this.phantomSpawns = phantomSpawns;
        this.nightVision = nightVision;
        this.destroyPearlOnDeath = destroyPearlOnDeath;
        this.dirty = false;
    }

    public UUID getplayerUuid() {
        return playerUuid;
    }

    public boolean isPublicChat() {
        return publicChat;
    }

    public void setPublicChat(boolean publicChat) {
        this.publicChat = publicChat;
    }

    public Audience getPrivateMessages() {
        return privateMessages;
    }

    public void setPrivateMessages(Audience privateMessages) {
        this.privateMessages = privateMessages;
    }

    public boolean isServerChatMessages() {
        return serverChatMessages;
    }

    public void setServerChatMessages(boolean serverChatMessages) {
        this.serverChatMessages = serverChatMessages;
    }

    public boolean isServerHotbarMessages() {
        return serverHotbarMessages;
    }

    public void setServerHotbarMessages(boolean serverHotbarMessages) {
        this.serverHotbarMessages = serverHotbarMessages;
    }

    public LimitedAudience getDeathMessages() {
        return deathMessages;
    }

    public void setDeathMessages(LimitedAudience deathMessages) {
        this.deathMessages = deathMessages;
    }

    public LimitedAudience getAdvancementMessages() {
        return advancementMessages;
    }

    public void setAdvancementMessages(LimitedAudience advancementMessages) {
        this.advancementMessages = advancementMessages;
    }

    public LimitedAudience getJoinLeaveMessages() {
        return joinLeaveMessages;
    }

    public void setJoinLeaveMessages(LimitedAudience joinLeaveMessages) {
        this.joinLeaveMessages = joinLeaveMessages;
    }

    public boolean isPaymentAlerts() {
        return paymentAlerts;
    }

    public void setPaymentAlerts(boolean paymentAlerts) {
        this.paymentAlerts = paymentAlerts;
    }

    public boolean isTeleportAlerts() {
        return teleportAlerts;
    }

    public void setTeleportAlerts(boolean teleportAlerts) {
        this.teleportAlerts = teleportAlerts;
    }

    public boolean isBountyAlerts() {
        return bountyAlerts;
    }

    public void setBountyAlerts(boolean bountyAlerts) {
        this.bountyAlerts = bountyAlerts;
    }

    public boolean isAuctionAlerts() {
        return auctionAlerts;
    }

    public void setAuctionAlerts(boolean auctionAlerts) {
        this.auctionAlerts = auctionAlerts;
    }

    public boolean isOrderAlerts() {
        return orderAlerts;
    }

    public void setOrderAlerts(boolean orderAlerts) {
        this.orderAlerts = orderAlerts;
    }

    public boolean isServerSounds() {
        return serverSounds;
    }

    public void setServerSounds(boolean serverSounds) {
        this.serverSounds = serverSounds;
    }

    public boolean isFollowAlerts() {
        return followAlerts;
    }

    public void setFollowAlerts(boolean followAlerts) {
        this.followAlerts = followAlerts;
    }

    public boolean isFastCrystals() {
        return fastCrystals;
    }

    public void setFastCrystals(boolean fastCrystals) {
        this.fastCrystals = fastCrystals;
    }

    public boolean isTotemParticles() {
        return totemParticles;
    }

    public void setTotemParticles(boolean totemParticles) {
        this.totemParticles = totemParticles;
    }

    public boolean isExplosionParticles() {
        return explosionParticles;
    }

    public void setExplosionParticles(boolean explosionParticles) {
        this.explosionParticles = explosionParticles;
    }

    public boolean isExplosionSounds() {
        return explosionSounds;
    }

    public void setExplosionSounds(boolean explosionSounds) {
        this.explosionSounds = explosionSounds;
    }

    public boolean isCombatTimer() {
        return combatTimer;
    }

    public void setCombatTimer(boolean combatTimer) {
        this.combatTimer = combatTimer;
    }

    public boolean isDisplayDonutPlus() {
        return displayDonutPlus;
    }

    public void setDisplayDonutPlus(boolean displayDonutPlus) {
        this.displayDonutPlus = displayDonutPlus;
    }

    public boolean isDisplayMoneyNametags() {
        return displayMoneyNametags;
    }

    public void setDisplayMoneyNametags(boolean displayMoneyNametags) {
        this.displayMoneyNametags = displayMoneyNametags;
    }

    public boolean isDisplayItemWorthLore() {
        return displayItemWorthLore;
    }

    public void setDisplayItemWorthLore(boolean displayItemWorthLore) {
        this.displayItemWorthLore = displayItemWorthLore;
    }

    public boolean isTeleportConfirmMenus() {
        return teleportConfirmMenus;
    }

    public void setTeleportConfirmMenus(boolean teleportConfirmMenus) {
        this.teleportConfirmMenus = teleportConfirmMenus;
    }

    public Audience getTeleportRequests() {
        return teleportRequests;
    }

    public void setTeleportRequests(Audience teleportRequests) {
        this.teleportRequests = teleportRequests;
    }

    public Audience getTeleportHereRequests() {
        return teleportHereRequests;
    }

    public void setTeleportHereRequests(Audience teleportHereRequests) {
        this.teleportHereRequests = teleportHereRequests;
    }

    public Audience getAllowPayments() {
        return allowPayments;
    }

    public void setAllowPayments(Audience allowPayments) {
        this.allowPayments = allowPayments;
    }

    public boolean isRandomizedCoords() {
        return randomizedCoords;
    }

    public void setRandomizedCoords(boolean randomizedCoords) {
        this.randomizedCoords = randomizedCoords;
    }

    public boolean isPrivateTransactions() {
        return privateTransactions;
    }

    public void setPrivateTransactions(boolean privateTransactions) {
        this.privateTransactions = privateTransactions;
    }

    public boolean isScoreboard() {
        return scoreboard;
    }

    public void setScoreboard(boolean scoreboard) {
        this.scoreboard = scoreboard;
    }

    public boolean isShowMoney() {
        return showMoney;
    }

    public void setShowMoney(boolean showMoney) {
        this.showMoney = showMoney;
    }

    public boolean isShowShards() {
        return showShards;
    }

    public void setShowShards(boolean showShards) {
        this.showShards = showShards;
    }

    public boolean isShowKills() {
        return showKills;
    }

    public void setShowKills(boolean showKills) {
        this.showKills = showKills;
    }

    public boolean isShowDeaths() {
        return showDeaths;
    }

    public void setShowDeaths(boolean showDeaths) {
        this.showDeaths = showDeaths;
    }

    public boolean isShowPlaytime() {
        return showPlaytime;
    }

    public void setShowPlaytime(boolean showPlaytime) {
        this.showPlaytime = showPlaytime;
    }

    public boolean isAuctionQuickBuy() {
        return auctionQuickBuy;
    }

    public void setAuctionQuickBuy(boolean auctionQuickBuy) {
        this.auctionQuickBuy = auctionQuickBuy;
    }

    public boolean isAuctionQuickSell() {
        return auctionQuickSell;
    }

    public void setAuctionQuickSell(boolean auctionQuickSell) {
        this.auctionQuickSell = auctionQuickSell;
    }

    public boolean isMobSpawns() {
        return mobSpawns;
    }

    public void setMobSpawns(boolean mobSpawns) {
        this.mobSpawns = mobSpawns;
    }

    public boolean isPhantomSpawns() {
        return phantomSpawns;
    }

    public void setPhantomSpawns(boolean phantomSpawns) {
        this.phantomSpawns = phantomSpawns;
    }

    public boolean isNightVision() {
        return nightVision;
    }

    public void setNightVision(boolean nightVision) {
        this.nightVision = nightVision;
    }

    public boolean isDestroyPearlOnDeath() {
        return destroyPearlOnDeath;
    }

    public void setDestroyPearlOnDeath(boolean destroyPearlOnDeath) {
        this.destroyPearlOnDeath = destroyPearlOnDeath;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void clearDirty() {
        this.dirty = false;
    }
}
