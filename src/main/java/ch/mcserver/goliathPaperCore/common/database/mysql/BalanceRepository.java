package ch.mcserver.goliathPaperCore.common.database.mysql;

import ch.mcserver.goliathPaperCore.module.player.balance.PlayerBalance;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class BalanceRepository {
    private final MySQLManager mySQLManager;

    public BalanceRepository(MySQLManager mySQLManager) {
        this.mySQLManager = mySQLManager;
    }

    public PlayerBalance getBalance(UUID uuid) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT money, shards FROM player_balances WHERE player_uuid = ?")) {
            statement.setString(1, uuid.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return new PlayerBalance(uuid, result.getBigDecimal("money"), result.getLong("shards"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load balance for " + uuid, e);
        }
    }

    public boolean addMoney(UUID uuid, BigDecimal amount) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE player_balances SET money = money + ? WHERE player_uuid = ? AND money <= ? - ?")) {
            statement.setBigDecimal(1, amount);
            statement.setString(2, uuid.toString());
            statement.setBigDecimal(3, new BigDecimal("999999999999999999.99"));
            statement.setBigDecimal(4, amount);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to add money for " + uuid, e);
        }
    }

    public boolean removeMoney(UUID uuid, BigDecimal amount) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE player_balances SET money = money - ? WHERE player_uuid = ? AND money >= ?")) {
            statement.setBigDecimal(1, amount);
            statement.setString(2, uuid.toString());
            statement.setBigDecimal(3, amount);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to remove money for " + uuid, e);
        }
    }

    public boolean addShards(UUID uuid, long amount) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE player_balances SET shards = shards + ? WHERE player_uuid = ? AND shards <= ? - ?")) {
            statement.setLong(1, amount);
            statement.setString(2, uuid.toString());
            statement.setLong(3, Long.MAX_VALUE);
            statement.setLong(4, amount);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to add shards for " + uuid, e);
        }
    }

    public boolean removeShards(UUID uuid, long amount) {
        try (Connection connection = mySQLManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE player_balances SET shards = shards - ? WHERE player_uuid = ? AND shards >= ?")) {
            statement.setLong(1, amount);
            statement.setString(2, uuid.toString());
            statement.setLong(3, amount);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to remove shards for " + uuid, e);
        }
    }

    public boolean transferMoney(UUID sender, UUID receiver, BigDecimal amount) {
        try (Connection connection = mySQLManager.getConnection()) {
            connection.setAutoCommit(false);

            try {
                UUID first = sender.toString().compareTo(receiver.toString()) < 0 ? sender : receiver;
                UUID second = first.equals(sender) ? receiver : sender;

                for (UUID uuid : new UUID[]{first, second}) {
                    try (PreparedStatement statement = connection.prepareStatement(
                            "SELECT player_uuid FROM player_balances WHERE player_uuid = ? FOR UPDATE")) {
                        statement.setString(1, uuid.toString());
                        try (ResultSet result = statement.executeQuery()) {
                            if (!result.next()) {
                                connection.rollback();
                                return false;
                            }
                        }
                    }
                }

                try (PreparedStatement debit = connection.prepareStatement(
                        "UPDATE player_balances SET money = money - ? WHERE player_uuid = ? AND money >= ?");
                     PreparedStatement credit = connection.prepareStatement(
                             "UPDATE player_balances SET money = money + ? WHERE player_uuid = ? AND money <= ? - ?")) {
                    debit.setBigDecimal(1, amount);
                    debit.setString(2, sender.toString());
                    debit.setBigDecimal(3, amount);

                    credit.setBigDecimal(1, amount);
                    credit.setString(2, receiver.toString());
                    credit.setBigDecimal(3, new BigDecimal("999999999999999999.99"));
                    credit.setBigDecimal(4, amount);

                    if (debit.executeUpdate() != 1 || credit.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to transfer money", e);
        }
    }

    public boolean transferShards(UUID sender, UUID receiver, long amount) {
        try (Connection connection = mySQLManager.getConnection()) {
            connection.setAutoCommit(false);

            try {
                UUID first = sender.toString().compareTo(receiver.toString()) < 0 ? sender : receiver;
                UUID second = first.equals(sender) ? receiver : sender;

                for (UUID uuid : new UUID[]{first, second}) {
                    try (PreparedStatement statement = connection.prepareStatement(
                            "SELECT player_uuid FROM player_balances WHERE player_uuid = ? FOR UPDATE")) {
                        statement.setString(1, uuid.toString());
                        try (ResultSet result = statement.executeQuery()) {
                            if (!result.next()) {
                                connection.rollback();
                                return false;
                            }
                        }
                    }
                }

                try (PreparedStatement debit = connection.prepareStatement(
                        "UPDATE player_balances SET shards = shards - ? WHERE player_uuid = ? AND shards >= ?");
                     PreparedStatement credit = connection.prepareStatement(
                             "UPDATE player_balances SET shards = shards + ? WHERE player_uuid = ? AND shards <= ? - ?")) {
                    debit.setLong(1, amount);
                    debit.setString(2, sender.toString());
                    debit.setLong(3, amount);

                    credit.setLong(1, amount);
                    credit.setString(2, receiver.toString());
                    credit.setLong(3, Long.MAX_VALUE);
                    credit.setLong(4, amount);

                    if (debit.executeUpdate() != 1 || credit.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to transfer shards", e);
        }
    }


}