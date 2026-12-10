package ch.mcserver.goliathPaperCore.common.database.mysql;

import ch.mcserver.goliathPaperCore.module.player.settings.PlayerSettings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PlayerSettingsRepository {

    private final MySQLManager mySQLManager;

    public PlayerSettingsRepository(MySQLManager mySQLManager) {
        this.mySQLManager = mySQLManager;
    }

    public void saveSettings(PlayerSettings settings) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                 UPDATE player_settings
                 SET public_chat = ?, private_messages = ?, server_chat_messages = ?,
                     server_hotbar_messages = ?, death_messages = ?, advancement_messages = ?,
                     join_leave_messages = ?, payment_alerts = ?, teleport_alerts = ?,
                     bounty_alerts = ?, auction_alerts = ?, order_alerts = ?,
                     server_sounds = ?, follow_alerts = ?, fast_crystals = ?,
                     totem_particles = ?, explosion_particles = ?, explosion_sounds = ?,
                     combat_timer = ?, display_donut_plus = ?, display_money_nametags = ?,
                     display_item_worth_lore = ?, teleport_confirm_menus = ?,
                     teleport_requests = ?, teleport_here_requests = ?, allow_payments = ?,
                     randomized_coords = ?, private_transactions = ?, scoreboard = ?,
                     show_money = ?, show_shards = ?, show_kills = ?, show_deaths = ?,
                     show_playtime = ?, auction_quick_buy = ?, auction_quick_sell = ?,
                     mob_spawns = ?, phantom_spawns = ?, night_vision = ?,
                     destroy_pearl_on_death = ?
                 WHERE player_uuid = ?
                 """)) {

            statement.setBoolean(1, settings.isPublicChat());
            statement.setString(2, settings.getPrivateMessages().name());
            statement.setBoolean(3, settings.isServerChatMessages());
            statement.setBoolean(4, settings.isServerHotbarMessages());
            statement.setString(5, settings.getDeathMessages().name());
            statement.setString(6, settings.getAdvancementMessages().name());
            statement.setString(7, settings.getJoinLeaveMessages().name());
            statement.setBoolean(8, settings.isPaymentAlerts());
            statement.setBoolean(9, settings.isTeleportAlerts());
            statement.setBoolean(10, settings.isBountyAlerts());
            statement.setBoolean(11, settings.isAuctionAlerts());
            statement.setBoolean(12, settings.isOrderAlerts());
            statement.setBoolean(13, settings.isServerSounds());
            statement.setBoolean(14, settings.isFollowAlerts());
            statement.setBoolean(15, settings.isFastCrystals());
            statement.setBoolean(16, settings.isTotemParticles());
            statement.setBoolean(17, settings.isExplosionParticles());
            statement.setBoolean(18, settings.isExplosionSounds());
            statement.setBoolean(19, settings.isCombatTimer());
            statement.setBoolean(20, settings.isDisplayDonutPlus());
            statement.setBoolean(21, settings.isDisplayMoneyNametags());
            statement.setBoolean(22, settings.isDisplayItemWorthLore());
            statement.setBoolean(23, settings.isTeleportConfirmMenus());
            statement.setString(24, settings.getTeleportRequests().name());
            statement.setString(25, settings.getTeleportHereRequests().name());
            statement.setString(26, settings.getAllowPayments().name());
            statement.setBoolean(27, settings.isRandomizedCoords());
            statement.setBoolean(28, settings.isPrivateTransactions());
            statement.setBoolean(29, settings.isScoreboard());
            statement.setBoolean(30, settings.isShowMoney());
            statement.setBoolean(31, settings.isShowShards());
            statement.setBoolean(32, settings.isShowKills());
            statement.setBoolean(33, settings.isShowDeaths());
            statement.setBoolean(34, settings.isShowPlaytime());
            statement.setBoolean(35, settings.isAuctionQuickBuy());
            statement.setBoolean(36, settings.isAuctionQuickSell());
            statement.setBoolean(37, settings.isMobSpawns());
            statement.setBoolean(38, settings.isPhantomSpawns());
            statement.setBoolean(39, settings.isNightVision());
            statement.setBoolean(40, settings.isDestroyPearlOnDeath());
            statement.setString(41, settings.getplayerUuid().toString());

            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e.toString());
        }
    }
}