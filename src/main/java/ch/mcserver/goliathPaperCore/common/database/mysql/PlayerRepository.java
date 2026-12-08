package ch.mcserver.goliathPaperCore.common.database.mysql;

import ch.mcserver.goliathPaperCore.module.player.PlayerObject;
import ch.mcserver.goliathPaperCore.module.player.balance.PlayerBalance;
import ch.mcserver.goliathPaperCore.module.player.options.PlayerOptions;
import ch.mcserver.goliathPaperCore.module.player.settings.Audience;
import ch.mcserver.goliathPaperCore.module.player.settings.LimitedAudience;
import ch.mcserver.goliathPaperCore.module.player.settings.PlayerSettings;
import ch.mcserver.goliathPaperCore.module.player.stats.PlayerStatistics;
import org.bukkit.GameMode;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerRepository {

    private final MySQLManager mySQLManager;

    public PlayerRepository(MySQLManager mySQLManager) {
        this.mySQLManager = mySQLManager;
    }

    public boolean exists(UUID uuid) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM players WHERE uuid = ?"
             )) {

            statement.setString(1, uuid.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to check player " + uuid, exception);
        }
    }

    public boolean existsByUsername(String name) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM players WHERE name = ?"
             )) {

            statement.setString(1, name);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to check player name " + name, exception);
        }
    }

    public void updateGameMode(UUID uuid, GameMode gameMode) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE player_options SET game_mode = ? WHERE player_uuid = ?"
             )) {

            statement.setString(1, gameMode.name());
            statement.setString(2, uuid.toString());

            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("No player_options row found for " + uuid);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Failed to update game mode for " + uuid, exception
            );
        }
    }

    public PlayerObject loadPlayer(UUID uuid) {
        try (Connection connection = mySQLManager.getConnection()) {
            String username;
            long firstJoin;
            long lastJoin;

            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT name, first_join, last_join FROM players WHERE uuid = ?"
            )) {
                statement.setString(1, uuid.toString());

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        return null;
                    }

                    username = resultSet.getString("name");
                    firstJoin = resultSet.getLong("first_join");
                    lastJoin = resultSet.getLong("last_join");
                }
            }

            ensureChildRows(connection, uuid);

            return new PlayerObject(
                    uuid,
                    username,
                    firstJoin,
                    lastJoin,
                    loadBalance(connection, uuid),
                    loadOptions(connection, uuid),
                    loadSettings(connection, uuid),
                    loadStatistics(connection, uuid)
            );
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to load player " + uuid, exception);
        }
    }

    public PlayerObject loadPlayerByUsername(String username) {
        UUID uuid;

        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT uuid FROM players WHERE name = ?"
             )) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                uuid = UUID.fromString(resultSet.getString("uuid"));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to load player name " + username, exception);
        }

        return loadPlayer(uuid);
    }

    private void ensureChildRows(Connection connection, UUID uuid) throws SQLException {
        for (String table : List.of("player_options", "player_balances", "player_settings", "player_stats")) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT IGNORE INTO " + table + " (player_uuid) VALUES (?)"
            )) {
                statement.setString(1, uuid.toString());
                statement.executeUpdate();
            }
        }
    }

    private PlayerOptions loadOptions(Connection connection, UUID uuid) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT sfmode, game_mode, fly_speed FROM player_options WHERE player_uuid = ?"
        )) {
            statement.setString(1, uuid.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Missing player_options for " + uuid);
                }

                return new PlayerOptions(
                        uuid,
                        resultSet.getBoolean("sfmode"),
                        GameMode.valueOf(resultSet.getString("game_mode")),
                        resultSet.getFloat("fly_speed")
                );
            }
        }
    }

    private PlayerBalance loadBalance(Connection connection, UUID uuid) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT money, shards FROM player_balances WHERE player_uuid = ?"
        )) {
            statement.setString(1, uuid.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Missing player_balances for " + uuid);
                }

                return new PlayerBalance(
                        uuid,
                        resultSet.getBigDecimal("money"),
                        resultSet.getLong("shards")
                );
            }
        }
    }

    private PlayerSettings loadSettings(Connection connection, UUID uuid) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM player_settings WHERE player_uuid = ?"
        )) {
            statement.setString(1, uuid.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Missing player_settings for " + uuid);
                }

                return new PlayerSettings(
                        uuid,
                        resultSet.getBoolean("public_chat"),
                        Audience.valueOf(resultSet.getString("private_messages")),
                        resultSet.getBoolean("server_chat_messages"),
                        resultSet.getBoolean("server_hotbar_messages"),
                        LimitedAudience.valueOf(resultSet.getString("death_messages")),
                        LimitedAudience.valueOf(resultSet.getString("advancement_messages")),
                        LimitedAudience.valueOf(resultSet.getString("join_leave_messages")),
                        resultSet.getBoolean("payment_alerts"),
                        resultSet.getBoolean("teleport_alerts"),
                        resultSet.getBoolean("bounty_alerts"),
                        resultSet.getBoolean("auction_alerts"),
                        resultSet.getBoolean("order_alerts"),
                        resultSet.getBoolean("server_sounds"),
                        resultSet.getBoolean("follow_alerts"),
                        resultSet.getBoolean("fast_crystals"),
                        resultSet.getBoolean("totem_particles"),
                        resultSet.getBoolean("explosion_particles"),
                        resultSet.getBoolean("explosion_sounds"),
                        resultSet.getBoolean("combat_timer"),
                        resultSet.getBoolean("display_donut_plus"),
                        resultSet.getBoolean("display_money_nametags"),
                        resultSet.getBoolean("display_item_worth_lore"),
                        resultSet.getBoolean("teleport_confirm_menus"),
                        Audience.valueOf(resultSet.getString("teleport_requests")),
                        Audience.valueOf(resultSet.getString("teleport_here_requests")),
                        Audience.valueOf(resultSet.getString("allow_payments")),
                        resultSet.getBoolean("randomized_coords"),
                        resultSet.getBoolean("private_transactions"),
                        resultSet.getBoolean("scoreboard"),
                        resultSet.getBoolean("show_money"),
                        resultSet.getBoolean("show_shards"),
                        resultSet.getBoolean("show_kills"),
                        resultSet.getBoolean("show_deaths"),
                        resultSet.getBoolean("show_playtime"),
                        resultSet.getBoolean("auction_quick_buy"),
                        resultSet.getBoolean("auction_quick_sell"),
                        resultSet.getBoolean("mob_spawns"),
                        resultSet.getBoolean("phantom_spawns"),
                        resultSet.getBoolean("night_vision"),
                        resultSet.getBoolean("destroy_pearl_on_death")
                );
            }
        }
    }

    private PlayerStatistics loadStatistics(Connection connection, UUID uuid) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT kills, deaths, playtime_ticks, blocks_placed, blocks_broken, mobs_killed FROM player_stats WHERE player_uuid = ?"
        )) {
            statement.setString(1, uuid.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Missing player_stats for " + uuid);
                }

                return new PlayerStatistics(
                        uuid,
                        resultSet.getLong("kills"),
                        resultSet.getLong("deaths"),
                        resultSet.getLong("playtime_ticks"),
                        resultSet.getLong("blocks_placed"),
                        resultSet.getLong("blocks_broken"),
                        resultSet.getLong("mobs_killed")
                );
            }
        }
    }

    public void save(PlayerObject playerObject) {
        savePlayerDataOnly(playerObject);
    }

    public void savePlayerDataOnly(PlayerObject playerObject) {
        UUID uuid = playerObject.getPlayerUuid();

        if (!uuid.equals(playerObject.getPlayerOptions().getPlayerUuid())
                || !uuid.equals(playerObject.getPlayerBalance().getPlayerUuid())
                || !uuid.equals(playerObject.getPlayerSettings().getplayerUuid())
                || !uuid.equals(playerObject.getPlayerStatistics().getplayerUuid())) {
            throw new IllegalArgumentException("Player component UUID mismatch for " + uuid);
        }

        try (Connection connection = mySQLManager.getConnection()) {
            connection.setAutoCommit(false);

            try {
                ensureChildRows(connection, uuid);
                savePlayer(connection, playerObject);
                saveOptions(connection, playerObject.getPlayerOptions());
                saveSettings(connection, playerObject.getPlayerSettings());
                saveStatistics(connection, playerObject.getPlayerStatistics());
                connection.commit();
            } catch (Exception exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    exception.addSuppressed(rollbackError);
                }
                throw exception;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to save player " + uuid, exception);
        }
    }

    private void savePlayer(Connection connection, PlayerObject playerObject) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE players SET name = ?, last_join = ? WHERE uuid = ?"
        )) {
            statement.setString(1, playerObject.getUsername());
            statement.setLong(2, playerObject.getLastJoin());
            statement.setString(3, playerObject.getPlayerUuid().toString());

            statement.executeUpdate();
        }
    }

    private void saveOptions(Connection connection, PlayerOptions options) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE player_options SET fly_speed = ? WHERE player_uuid = ?"
        )) {
            statement.setFloat(1, options.getFlySpeed());
            statement.setString(2, options.getPlayerUuid().toString());
            statement.executeUpdate();
        }
    }

    public void updateSfmode(UUID uuid, boolean enabled) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE player_options SET sfmode = ? WHERE player_uuid = ?"
             )) {

            statement.setBoolean(1, enabled);
            statement.setString(2, uuid.toString());

            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("No player_options row found for " + uuid);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to update SFmode for " + uuid, exception);
        }
    }

    private void saveSettings(Connection connection, PlayerSettings settings) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                """
                    UPDATE player_settings
                    SET public_chat = ?, private_messages = ?, server_chat_messages = ?, server_hotbar_messages = ?, death_messages = ?, advancement_messages = ?, join_leave_messages = ?, payment_alerts = ?, teleport_alerts = ?, bounty_alerts = ?, auction_alerts = ?, order_alerts = ?, server_sounds = ?, follow_alerts = ?, fast_crystals = ?, totem_particles = ?, explosion_particles = ?, explosion_sounds = ?, combat_timer = ?, display_donut_plus = ?, display_money_nametags = ?, display_item_worth_lore = ?, teleport_confirm_menus = ?, teleport_requests = ?, teleport_here_requests = ?, allow_payments = ?, randomized_coords = ?, private_transactions = ?, scoreboard = ?, show_money = ?, show_shards = ?, show_kills = ?, show_deaths = ?, show_playtime = ?, auction_quick_buy = ?, auction_quick_sell = ?, mob_spawns = ?, phantom_spawns = ?, night_vision = ?, destroy_pearl_on_death = ?
                    WHERE player_uuid = ?
                    """
        )) {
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
        }
    }

    private void saveStatistics(Connection connection, PlayerStatistics statistics) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                """
                    UPDATE player_stats
                    SET kills = ?, deaths = ?, playtime_ticks = ?, blocks_placed = ?, blocks_broken = ?, mobs_killed = ?
                    WHERE player_uuid = ?
                    """
        )) {
            statement.setLong(1, statistics.getKills());
            statement.setLong(2, statistics.getDeaths());
            statement.setLong(3, statistics.getPlaytimeTicks());
            statement.setLong(4, statistics.getBlocksPlaced());
            statement.setLong(5, statistics.getBlocksBroken());
            statement.setLong(6, statistics.getmobsKilled());
            statement.setString(7, statistics.getplayerUuid().toString());
            statement.executeUpdate();
        }
    }

    public boolean changeMoney(UUID uuid, BigDecimal amount) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE player_balances SET money = money + ? WHERE player_uuid = ? AND money + ? >= 0"
             )) {
            statement.setBigDecimal(1, amount);
            statement.setString(2, uuid.toString());
            statement.setBigDecimal(3, amount);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to change money for " + uuid, exception);
        }
    }

    public boolean changeShards(UUID uuid, long amount) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE player_balances SET shards = shards + ? WHERE player_uuid = ? AND shards + ? >= 0"
             )) {
            statement.setLong(1, amount);
            statement.setString(2, uuid.toString());
            statement.setLong(3, amount);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to change shards for " + uuid, exception);
        }
    }

    public List<String> getAllUsernames() {
        List<String> usernames = new ArrayList<>();

        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT name FROM players"
             );
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                usernames.add(resultSet.getString("name"));
            }

            return usernames;
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to load player names", exception);
        }
    }

    public List<String> getAllPunishedUsernames() {
        List<String> usernames = new ArrayList<>();

        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT DISTINCT players.name FROM players INNER JOIN player_punishments ON players.uuid = player_punishments.player_uuid"
             );
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                usernames.add(resultSet.getString("name"));
            }

            return usernames;
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to load punished player names", exception);
        }
    }
}