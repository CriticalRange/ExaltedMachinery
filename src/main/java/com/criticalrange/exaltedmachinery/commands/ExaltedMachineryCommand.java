package com.criticalrange.exaltedmachinery.commands;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.criticalrange.exaltedmachinery.util.EnergySystemDemo;

import javax.annotation.Nonnull;

/**
 * Main command for Exalted Machinery.
 * Usage: /exalted_machinery [demo]
 */
public class ExaltedMachineryCommand extends CommandBase {

    public ExaltedMachineryCommand(String name, String description) {
        super(name, description);
    }

    @Override
    protected void executeSync(@Nonnull CommandContext context) {
        context.sendMessage(Message.raw("§6=== Exalted Machinery ==="));
        context.sendMessage(Message.raw("§7An IndustrialCraft 2-inspired mod for Hytale"));
        context.sendMessage(Message.raw("§e"));
        context.sendMessage(Message.raw("§aPhase 2 Complete!"));
        context.sendMessage(Message.raw("§7  ⚡ EM Energy System"));
        context.sendMessage(Message.raw("§7  🔥 Coal Generator"));
        context.sendMessage(Message.raw("§7  ⚙️  Electric Furnace"));
        context.sendMessage(Message.raw("§7  🔌 Copper Cable"));
        context.sendMessage(Message.raw("§e"));
        context.sendMessage(Message.raw("§aRunning Energy System Demo..."));
        context.sendMessage(Message.raw("§7Check the server console for output!"));
        
        // Run the demo
        EnergySystemDemo.runSimulation();
        
        context.sendMessage(Message.raw("§aDemo complete!"));
    }
}
