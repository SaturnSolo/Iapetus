package org.example.events;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.example.database.Database;

public class InteractionLogger extends ListenerAdapter {
  @Override
  public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
    if (event.getGuild() == null) return;
    Database.logUserGuild(event.getUser().getIdLong(), event.getGuild().getIdLong());
  }

  @Override
  public void onButtonInteraction(ButtonInteractionEvent event) {
    if (event.getGuild() == null) return;
    Database.logUserGuild(event.getUser().getIdLong(), event.getGuild().getIdLong());
  }
}
