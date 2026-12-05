package org.example.commands;

import java.util.List;
import java.util.Random;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.example.structures.IapetusCommand;

public class RandomCommand extends IapetusCommand {
  private static final List<String> COMPLIMENTS =
      List.of(
          "**🍓**",
          "**Sending all the hugs**",
          "**Don’t forget to eat**",
          "**The world may be hard but keep going**",
          "**Send love to the moss!**",
          "**I am but a moss moon**",
          "**You are amazing**",
          "**You are doing great**",
          "**I hope you are having a lovely day**",
          "**You’re more helpful than you realize**",
          "**Your kindness is a balm to all who encounter it**",
          "**You’re great at figuring stuff out**",
          "**Your creative potential seems limitless**",
          "**You are making a difference**",
          "**Our community is better because you’re in it**",
          "**I’m proud of how far you have come and for never giving up**",
          "**I love that you can always find that silver lining in bad situations**",
          "**You are always so thoughtful and considerate**",
          "**You have a real talent for writing and communicating**",
          "**You radiate compassion**");

  private final Random rng;

  public RandomCommand(Random rng) {
    super("random", "sends something random");
    this.rng = rng;
  }

  @Override
  public boolean runCommand(SlashCommandInteractionEvent event) {
    String compliment = COMPLIMENTS.get(rng.nextInt(COMPLIMENTS.size()));

    // Send the compliment as a message
    event.reply(compliment).queue();
    return true;
  }
}
