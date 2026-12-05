package org.example.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SQLiteDataSource {
  private static final HikariConfig config = new HikariConfig();
  private static final HikariDataSource ds;
  private static final File dbPath =
      new File("./database.db"); // Update the path to the desired location of the database file

  /*
   * if it doesn't work put ../ also if you are going to export put ./
   */
  static {
    config.setJdbcUrl("jdbc:sqlite:" + dbPath.getAbsolutePath());
    config.setConnectionTestQuery("SELECT 1");
    config.addDataSourceProperty("cachePrepStmts", "true");
    config.addDataSourceProperty("prepStmtCacheSize", "250");
    config.addDataSourceProperty("prepStmtCacheCqlLimit", "2048");
    config.setMaximumPoolSize(15);
    config.setMaxLifetime(1800000);
    config.setMinimumIdle(5);
    ds = new HikariDataSource(config);

    try (final Connection connection = getConnection();
        final Statement statement = connection.createStatement()) {
      statement.execute(
          """
            CREATE TABLE "UserInfo" (
            	"userId"	INTEGER NOT NULL,
            	"berryCount"	INTEGER NOT NULL DEFAULT 0 CHECK("berryCount" >= 0),
            	"lastClaimTime"	INTEGER NOT NULL DEFAULT 0,
            	PRIMARY KEY("userId")
            ) STRICT;
             CREATE TABLE "UserGuilds" (
            	"userId"	INTEGER NOT NULL,
            	"guildId"	INTEGER NOT NULL,
            	UNIQUE("userId","guildId"),
            	FOREIGN KEY("userId") REFERENCES "UserInfo"("userId")
            ) STRICT;
            CREATE TABLE "Inventory" (
            	"userId"	INTEGER NOT NULL,
            	"itemId"	TEXT NOT NULL,
            	PRIMARY KEY("itemId"),
            	FOREIGN KEY("userId") REFERENCES "UserInfo"("userId")
            ) STRICT;
            CREATE TABLE "IgnoredChannels" (
            	"guildId"	INTEGER NOT NULL,
            	"channelId"	INTEGER NOT NULL,
            	UNIQUE("guildId","channelId")
            ) STRICT;
            CREATE TABLE "LootLog" (
            	"userId"	INTEGER NOT NULL,
            	"loot"	TEXT NOT NULL,
            	"timestamp"	INTEGER NOT NULL DEFAULT (unixepoch()),
            	FOREIGN KEY("userId") REFERENCES "UserInfo"("userId")
            ) STRICT;
            CREATE TABLE "PetLog" (
            	"userId"	INTEGER NOT NULL,
            	"petName"	TEXT NOT NULL,
            	"timestamp"	INTEGER NOT NULL DEFAULT (unixepoch()),
            	FOREIGN KEY("userId") REFERENCES "UserInfo"("userId")
            ) STRICT;
            """);
      //			statement.execute("CREATE TABLE IF NOT EXISTS user_berries (" + "user_id VARCHAR(20)
      // PRIMARY KEY,"
      //					+ "berry_count INTEGER NOT NULL DEFAULT 0" + ");");
      //
      //			statement.execute("CREATE TABLE IF NOT EXISTS ignored_channels (" + "id INTEGER PRIMARY
      // KEY AUTOINCREMENT,"
      //					+ "guild_id VARCHAR(20) NOT NULL," + "channel_id VARCHAR(20) NOT NULL" + ");");
      //
      //			statement.execute("CREATE TABLE IF NOT EXISTS inventory (" + "id INTEGER PRIMARY KEY
      // AUTOINCREMENT,"
      //					+ "user_id VARCHAR(20) NOT NULL," + "item_name VARCHAR(100) NOT NULL" + ");");
      //
      //			statement.execute("CREATE TABLE IF NOT EXISTS hatch_log (" + "id INTEGER PRIMARY KEY
      // AUTOINCREMENT,"
      //					+ "user_id VARCHAR(20) NOT NULL," + "pet VARCHAR(100) NOT NULL" + ");");
      //
      //			statement.execute("CREATE TABLE IF NOT EXISTS key_log (" + "id INTEGER PRIMARY KEY
      // AUTOINCREMENT,"
      //					+ "user_id VARCHAR(20) NOT NULL," + "loot VARCHAR(100) NOT NULL" + ");");
      //
      //			statement.execute("CREATE TABLE IF NOT EXISTS user_guilds (" + "user_id VARCHAR(20) NOT
      // NULL,"
      //					+ "guild_id VARCHAR(20) NOT NULL," + "PRIMARY KEY (user_id, guild_id)" + ");");
      //
      //			statement.execute("CREATE TABLE IF NOT EXISTS daily_claims (" + "user_id VARCHAR(20) NOT
      // NULL,"
      //					+ "last_claim INTEGER NOT NULL," + "PRIMARY KEY (user_id)" + ");");

    } catch (SQLException ignored) {
    }
  }

  private SQLiteDataSource() {}

  public static Connection getConnection() throws SQLException {
    return ds.getConnection();
  }
}
