package org.example.commands;

import java.time.Instant;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.example.Economy;
import org.example.structures.IapetusCommand;

public class DailyCommand extends IapetusCommand {
  private static final long DAY = 3600 * 24;
  private final Economy economy;

  public DailyCommand(Economy economy) {
    super("daily", "Daily bonus");
    this.economy = economy;
  }

  @Override
  public boolean runCommand(SlashCommandInteractionEvent event) {
    long userId = event.getUser().getIdLong();
    long currentTime = Instant.now().getEpochSecond();
    long lastClaim = economy.getLastClaim(userId);

    if (currentTime - lastClaim < DAY) {
      event.reply("You've already claimed your daily bonus today!").queue();
      return true;
    }

    int baseReward = 6;
    int bonusAmount = lastClaim + DAY == currentTime ? baseReward * 2 : baseReward;

    economy.reward(userId, bonusAmount);
    economy.recordClaimFor(userId);

    event.reply("**Daily bonus claimed! You received %d berries.**".formatted(bonusAmount)).queue();
    return true;
  }
}
