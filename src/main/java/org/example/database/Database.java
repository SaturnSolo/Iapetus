package org.example.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import org.example.structures.Inventory;
import org.example.types.ItemId;

@SuppressWarnings("SqlNoDataSourceInspection")
public class Database {

  // Inventory + items
  public static Inventory getUserInventory(long userId) {
    Map<ItemId, Integer> items = new EnumMap<>(ItemId.class);
    try (final Connection connection = SQLiteDataSource.getConnection();
        final PreparedStatement ps =
            connection.prepareStatement(
                "SELECT itemId, COUNT(*) AS itemCount FROM inventory WHERE userId = ? GROUP BY itemId")) {

      ps.setLong(1, userId);
      try (final ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          try {
            items.put(ItemId.valueOf(rs.getString("itemId").toUpperCase()), rs.getInt("itemCount"));
          } catch (IllegalArgumentException ignored) {
          }
        }
      }
    } catch (SQLException ignored) {
    }
    return new Inventory(items);
  }

  public static boolean hasItem(long userId, String id, int amount) {
    try (final Connection connection = SQLiteDataSource.getConnection();
        final PreparedStatement ps =
            connection.prepareStatement(
                "SELECT COUNT(*) FROM inventory WHERE userId = ? AND itemId = ?")) {
      ps.setLong(1, userId);
      ps.setString(2, id);

      try (final ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          int count = rs.getInt(1);
          return count >= amount;
        }
      }
    } catch (SQLException ignored) {
    }
    return false;
  }

  public static void giveItem(long userId, String id) {
    try (final Connection connection = SQLiteDataSource.getConnection();
        final PreparedStatement ps =
            connection.prepareStatement("INSERT INTO inventory (userId, itemId) VALUES (?, ?)")) {
      ps.setLong(1, userId);
      ps.setString(2, id);
      ps.executeUpdate();
    } catch (SQLException ignored) {
    }
  }

  public static void takeItem(long userId, String id) {
    try (final Connection connection = SQLiteDataSource.getConnection();
        final PreparedStatement ps =
            connection.prepareStatement(
                "DELETE FROM inventory WHERE rowid = ( SELECT rowid from inventory where userId = ? AND itemId = ? LIMIT 1 )")) {
      ps.setLong(1, userId);
      ps.setString(2, id);
      ps.executeUpdate();
    } catch (SQLException ignored) {
    }
  }

  // Pets
  public static List<String> getHatchedPets(long userId) {
    List<String> petList = new ArrayList<>();

    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement("SELECT petName FROM PetLog WHERE userId = ?")) {
      ps.setLong(1, userId);

      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          petList.add(rs.getString("petName"));
        }
      }
    } catch (SQLException ignored) {
    }
    return petList;
  }

  // Berries
  public static void giveBerries(long userId, int amount) {
    try (final Connection connection = SQLiteDataSource.getConnection();
        final PreparedStatement ps =
            connection.prepareStatement(
                "INSERT INTO UserInfo (userId, berryCount) VALUES (?1, ?2) ON CONFLICT(userId) DO UPDATE SET berryCount = berryCount + ?2")) {
      ps.setLong(1, userId);
      ps.setInt(2, amount);
      ps.executeUpdate();
    } catch (SQLException ignored) {
    }
  }

  public static void takeBerries(long userId, int amount) {
    giveBerries(userId, -amount);
  }

  public static int getBerryAmount(long userId) {
    try (final Connection connection = SQLiteDataSource.getConnection();
        final PreparedStatement ps =
            connection.prepareStatement("SELECT berryCount FROM UserInfo WHERE userId = ?")) {
      ps.setLong(1, userId);
      try (final ResultSet rs = ps.executeQuery()) {
        return rs.next() ? rs.getInt("berryCount") : 0;
      }
    } catch (SQLException ignored) {
    }
    return 0;
  }

  public static long getLastClaimTime(long userId) {
    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement("SELECT lastClaimTime FROM UserInfo WHERE userId = ?")) {
      ps.setLong(1, userId);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() ? rs.getLong("lastClaimTime") : 0;
      }
    } catch (SQLException ignored) {
    }

    return 0;
  }

  public static void updateLastClaimDate(long userId) {
    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement(
                "INSERT INTO UserInfo (userId, lastClaimTime) VALUES (?1, unixepoch()) ON CONFLICT(userId) DO UPDATE SET lastClaimTime = unixepoch()")) {
      ps.setLong(1, userId);
      ps.executeUpdate();
    } catch (SQLException ignored) {
    }
  }

  public static Map<Long, Integer> getTopNBerryHolders(long guildId, int n) {
    Map<Long, Integer> result = new LinkedHashMap<>();
    try (Connection conn = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            conn.prepareStatement(
                "SELECT ui.userId, ui.berryCount FROM UserInfo ui "
                    + "JOIN UserGuilds ug ON ui.userId = ug.userId "
                    + "WHERE ug.guildId = ? ORDER BY ui.berryCount DESC LIMIT ?")) {
      ps.setLong(1, guildId);
      ps.setInt(2, n);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) result.put(rs.getLong("userId"), rs.getInt("berryCount"));
      }
    } catch (SQLException ignored) {
    }
    return result;
  }

  // Ignored channels
  public static void addIgnoredChannel(long guildId, long channelId) {
    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement(
                "INSERT INTO IgnoredChannels (guildId, channelId) VALUES (?, ?)")) {
      ps.setLong(1, guildId);
      ps.setLong(2, channelId);
      ps.executeUpdate();
    } catch (SQLException ignored) {
    }
  }

  public static void removeIgnoredChannel(long guildId, long channelId) {
    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement(
                "DELETE FROM IgnoredChannels WHERE guildId = ? AND channelId = ?")) {
      ps.setLong(1, guildId);
      ps.setLong(2, channelId);
    } catch (SQLException ignored) {
    }
  }

  public static List<Long> getIgnoredChannels(long guildId) {
    List<Long> channels = new ArrayList<>();
    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement(
                "SELECT channelId FROM IgnoredChannels WHERE guildId = ?")) {
      ps.setLong(1, guildId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) channels.add(Long.parseLong(rs.getString("channel_id")));
      }
    } catch (SQLException ignored) {
    }
    return channels;
  }

  // Logging
  public static void logUserGuild(long userId, long guildId) {
    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement(
                "INSERT OR IGNORE INTO UserGuilds (userId, guildId) VALUES (?, ?)")) {
      ps.setLong(1, userId);
      ps.setLong(2, guildId);
      ps.executeUpdate();
    } catch (SQLException ignored) {
    }
  }

  public static void logLootInDatabase(long userId, String loot) {
    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement("INSERT INTO LootLog (userId, loot) VALUES (?, ?)")) {
      ps.setLong(1, userId);
      ps.setString(2, loot);
      ps.executeUpdate();
    } catch (SQLException ignored) {
    }
  }

  public static void logHatchInDatabase(long userId, String pet) {
    try (Connection connection = SQLiteDataSource.getConnection();
        PreparedStatement ps =
            connection.prepareStatement("INSERT INTO PetLog (userId, petName) VALUES (?, ?)")) {
      ps.setLong(1, userId);
      ps.setString(2, pet);
      ps.executeUpdate();
    } catch (SQLException ignored) {
    }
  }
}
