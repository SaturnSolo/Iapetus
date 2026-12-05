package org.example.commands;

import java.util.List;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.unions.GuildChannelUnion;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import org.example.database.Database;
import org.example.structures.IapetusCommand;

public class IgnoredChannels extends IapetusCommand {
  public IgnoredChannels() {
    super(
        Commands.slash("ignored-channels", "ignored channels")
            .addSubcommands(
                new SubcommandData("add", "add a channel to ignorelist")
                    .addOption(
                        OptionType.CHANNEL, "channel", "choose channels for to ignore", true),
                new SubcommandData("remove", "remove a channel from ignorelist")
                    .addOption(
                        OptionType.CHANNEL, "channel", "choose channels for to ignore", true),
                new SubcommandData("list", "list all ignored channels"))
            .setDefaultPermissions(
                DefaultMemberPermissions.enabledFor(
                    Permission.MANAGE_CHANNEL, Permission.MANAGE_SERVER)));
  }

  @Override
  public boolean runCommand(SlashCommandInteractionEvent event) {
    Guild guild = event.getGuild();
    if (guild == null) {
      event.reply("This command can only be used in a server.").queue();
      return true;
    }
    long guildId = guild.getIdLong();

    switch (event.getSubcommandName()) {
      case "add":
        {
          GuildChannelUnion channel = event.getOption("channel").getAsChannel(); // NPE impossible
          if (Database.getIgnoredChannels(guild.getIdLong()).contains(channel.getIdLong())) {
            event.reply("**This channel is already ignored.**").setEphemeral(true).queue();
            return true;
          }

          Database.addIgnoredChannel(guildId, channel.getIdLong());
          event
              .reply("%s **has been ignored.**".formatted(channel.getAsMention()))
              .setEphemeral(true)
              .queue();
        }
      case "remove":
        {
          GuildChannelUnion channel = event.getOption("channel").getAsChannel(); // NPE impossible
          Database.removeIgnoredChannel(guildId, channel.getIdLong());
          event
              .reply(
                  "%s **has been removed from ignored channels.**"
                      .formatted(channel.getAsMention()))
              .setEphemeral(true)
              .queue();
        }
      case "list":
        {
          List<Long> channels = Database.getIgnoredChannels(guildId);
          StringBuilder stringList = new StringBuilder();
          channels.forEach(id -> stringList.append("- <#").append(id).append(">\n"));
          event
              .reply("**List of ignored channels:**\n%s".formatted(stringList))
              .setEphemeral(true)
              .queue();
          return true;
        }

      case null:
      default:
        break; // Neither can happen
    }

    return true;
  }
}
