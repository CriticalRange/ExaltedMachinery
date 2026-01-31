package com.criticalrange.exaltedmachinery.commands;

import com.criticalrange.exaltedmachinery.core.MachineManager;
import com.criticalrange.exaltedmachinery.machines.generator.CoalGenerator;
import com.criticalrange.exaltedmachinery.machines.processing.ElectricFurnace;
import com.criticalrange.exaltedmachinery.network.cables.CopperCable;
import com.criticalrange.exaltedmachinery.blocks.MachineBlockEntity;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.math.vector.Vector3i;

import javax.annotation.Nonnull;

/**
 * Command to manage machines in the world.
 * Usage: /machine spawn|clear|status type x y z
 */
public class MachineCommand extends CommandBase {

    public MachineCommand(String name, String description) {
        super(name, description);
    }

    @Override
    protected void executeSync(@Nonnull CommandContext context) {
        context.sendMessage(Message.raw("§6=== Exalted Machinery - Machine Commands ==="));
        context.sendMessage(Message.raw("§e"));
        context.sendMessage(Message.raw("§aSetup a test network:"));
        context.sendMessage(Message.raw("§7  /machine setup §f- Creates generator→cable→furnace setup"));
        context.sendMessage(Message.raw("§e"));
        context.sendMessage(Message.raw("§aCommands:"));
        context.sendMessage(Message.raw("§7  /machine status §f- Show all machines"));
        context.sendMessage(Message.raw("§7  /machine clear §f- Remove all machines"));
        context.sendMessage(Message.raw("§7  /machine test §f- Run a 10-second live test"));
        context.sendMessage(Message.raw("§e"));
        
        // For now, let's just setup a test network automatically
        setupTestNetwork(context);
    }
    
    /**
     * Sets up a test network: generator at (0,0,0), cable at (1,0,0), furnace at (2,0,0)
     */
    private void setupTestNetwork(CommandContext context) {
        MachineManager manager = MachineManager.getInstance();

        // Clear existing machines
        manager.clear();

        context.sendMessage(Message.raw("§aCreating test network..."));

        // Create a coal generator
        CoalGenerator generator = new CoalGenerator();
        generator.startBurning(1600); // Start with coal
        MachineBlockEntity generatorEntity = new MachineBlockEntity(generator, new Vector3i(0, 0, 0));
        manager.registerMachine(0, 0, 0, generatorEntity);
        context.sendMessage(Message.raw("§7  [0,0,0] §6Coal Generator §7(burning coal)"));

        // Create a copper cable
        CopperCable cable = new CopperCable(1, 0, 0);
        manager.registerCable(1, 0, 0, cable);
        context.sendMessage(Message.raw("§7  [1,0,0] §eCopper Cable"));

        // Create an electric furnace
        ElectricFurnace furnace = new ElectricFurnace();
        furnace.startProcessing(); // Start processing
        MachineBlockEntity furnaceEntity = new MachineBlockEntity(furnace, new Vector3i(2, 0, 0));
        manager.registerMachine(2, 0, 0, furnaceEntity);
        context.sendMessage(Message.raw("§7  [2,0,0] §bElectric Furnace §7(processing)"));

        context.sendMessage(Message.raw("§e"));
        context.sendMessage(Message.raw("§aTest network created!"));
        context.sendMessage(Message.raw("§7The machines are now ticking in real-time."));
        context.sendMessage(Message.raw("§7Watch the server console for status updates!"));
        context.sendMessage(Message.raw("§e"));
        context.sendMessage(Message.raw("§aNetwork:"));
        context.sendMessage(Message.raw("§7  Generator §e→ §7Cable §e→ §7Furnace"));
        context.sendMessage(Message.raw("§7  §6[Burning] §e→ §7[32 EM/tick] §e→ §b[Processing]"));
    }
}
