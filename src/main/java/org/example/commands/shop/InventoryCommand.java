package org.example.commands.shop;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import org.example.ItemManager;
import org.example.database.Database;
import org.example.items.Item;
import org.example.structures.IapetusCommand;
import org.example.structures.Inventory;
import org.example.utils.IapetusColor;

public class InventoryCommand extends IapetusCommand {
  private final ItemManager itemMgr;

  public InventoryCommand(ItemManager itemMgr) {
    super("inventory", "opens your inventory");
    this.itemMgr = itemMgr;
  }

  @Override
  public boolean runCommand(SlashCommandInteractionEvent event) {
    Inventory inventory = Database.getUserInventory(event.getUser().getIdLong());
    EmbedBuilder embed =
        new EmbedBuilder()
            .setTitle("Inventory")
            .setColor(IapetusColor.BODY)
            .setDescription(inventory.isEmpty() ? "Your inventory is empty." : "");

    inventory
        .items()
        .forEach(
            (itemId, count) -> {
              Item item = itemMgr.getItem(itemId);
              embed.addField(
                  item.getString(),
                  "> " + item.getDescription() + "\nQuantity: %d".formatted(count),
                  true);
            });
    event.replyEmbeds(embed.build()).queue();

    return true;
  }
}
