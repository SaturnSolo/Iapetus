package org.example.items;

import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.example.ItemManager;
import org.example.types.ItemId;

public class ShinyItem extends Item {
  private final ItemManager itemMgr;

  public ShinyItem(ItemManager itemMgr) {
    super(ItemId.SHINY, "Shiny", "Looks shiny", Emoji.fromUnicode("✨"));
    this.itemMgr = itemMgr;
  }

  @Override
  public boolean use(SlashCommandInteractionEvent event) {
    itemMgr.giveItem(event.getUser().getIdLong(), ItemId.KEY);
    event.reply("**This item sparkles ✨ and explodes 💥 into a key!**").queue();
    return true;
  }
}
