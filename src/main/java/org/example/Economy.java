package org.example;

import java.util.Map;
import org.example.database.Database;
import org.example.types.ItemId;

public class Economy {
  private final ItemManager itemMgr;

  public Economy(ItemManager itemMgr) {
    this.itemMgr = itemMgr;
  }

  public enum TransferResult {
    OK,
    SELF_TRANSFER,
    BAD_AMOUNT,
    INSUFFICIENT_FUNDS
  }

  public int getBalance(long userId) {
    return Database.getBerryAmount(userId);
  }

  public Map<Long, Integer> getLeaderboard(long guildId, int limit) {
    return Database.getTopNBerryHolders(guildId, limit);
  }

  public long getLastClaim(long userId) {
    return Database.getLastClaimTime(userId);
  }

  public void reward(long userId, int amount) {
    Database.giveBerries(userId, amount);
  }

  public TransferResult transfer(long from, long to, int amount) {
    if (amount <= 0) return TransferResult.BAD_AMOUNT;
    if (from == to) return TransferResult.SELF_TRANSFER;
    if (getBalance(from) < amount) return TransferResult.INSUFFICIENT_FUNDS;

    Database.takeBerries(from, amount);
    Database.giveBerries(to, amount);
    return TransferResult.OK;
  }

  public void recordClaimFor(long userId) {
    Database.updateLastClaimDate(userId);
  }

  public boolean purchase(long userId, ItemId itemId, int cost) {
    if (getBalance(userId) < cost) return false;
    Database.takeBerries(userId, cost);
    itemMgr.giveItem(userId, itemId);
    return true;
  }
}
