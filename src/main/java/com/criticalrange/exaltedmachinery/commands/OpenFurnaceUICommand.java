package com.criticalrange.exaltedmachinery.commands;

import com.criticalrange.exaltedmachinery.ui.ElectricFurnaceUI;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.command.Command;
import com.hypixel.hytale.server.core.command.CommandContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

/**
 * Debug command to open the Electric Furnace custom UI.
 */
public class OpenFurnaceUICommand extends Command {

    public OpenFurnaceUICommand() {
        super("furnaceui", "Opens the Electric Furnace custom UI for testing");
    }

    @Override
    public void execute(CommandContext context) {
        if (context.getSender() instanceof Player) {
            Player player = (Player) context.getSender();

            // Open the custom Electric Furnace UI
            player.getPageManager().openCustomPage(
                player.getReference(),
                player.getStore(),
                new ElectricFurnaceUI.playerRef()
            );

            player.sendMessage("Opening Electric Furnace UI...");
        }
    }
}
