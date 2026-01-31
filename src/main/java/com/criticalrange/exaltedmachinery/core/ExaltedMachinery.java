package com.criticalrange.exaltedmachinery.core;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.event.events.ecs.PlaceBlockEvent;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.criticalrange.exaltedmachinery.events.ExaltedMachineryEvent;
import com.criticalrange.exaltedmachinery.events.BlockEventHandler;
import com.criticalrange.exaltedmachinery.commands.ExaltedMachineryCommand;
import com.criticalrange.exaltedmachinery.commands.MachineCommand;
import com.criticalrange.exaltedmachinery.config.EMConfig;
import com.criticalrange.exaltedmachinery.blockstate.MachineBlockStateRegistry;
import com.criticalrange.exaltedmachinery.interaction.OpenElectricFurnaceInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

import javax.annotation.Nonnull;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Main plugin class for Exalted Machinery.
 * An IndustrialCraft 2-inspired industrial automation mod for Hytale.
 */
public class ExaltedMachinery extends JavaPlugin {

    private static ExaltedMachinery instance;
    private Timer tickTimer;
    private JavaPluginInit pluginInit;

    public ExaltedMachinery(@Nonnull JavaPluginInit init) {
        super(init);
        instance = this;
        this.pluginInit = init;
    }

    @Override
    protected void setup() {
        // Load configuration
        EMConfig.load();
        System.out.println("[ExaltedMachinery] Loaded configuration");

        // Register custom BlockState types
        try {
            MachineBlockStateRegistry.registerAll();
            System.out.println("[ExaltedMachinery] Registered custom BlockState types: coal_generator, electric_furnace");
        } catch (Exception e) {
            System.err.println("[ExaltedMachinery] Failed to register BlockState types: " + e.getMessage());
            e.printStackTrace();
        }

        // Register custom interactions
        try {
            this.getCodecRegistry(Interaction.CODEC).register(
                "ExaltedMachinery_OpenElectricFurnace",
                OpenElectricFurnaceInteraction.class,
                OpenElectricFurnaceInteraction.CODEC
            );
            System.out.println("[ExaltedMachinery] Registered custom interaction: OpenElectricFurnace");
        } catch (Exception e) {
            System.err.println("[ExaltedMachinery] Failed to register interaction: " + e.getMessage());
            e.printStackTrace();
        }

        // Register commands
        this.getCommandRegistry().registerCommand(new ExaltedMachineryCommand("exalted_machinery", "Exalted Machinery info and demo"));
        this.getCommandRegistry().registerCommand(new MachineCommand("machine", "Manage Exalted Machinery machines"));

        // Register events
        this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, ExaltedMachineryEvent::onPlayerReady);
        this.getEventRegistry().registerGlobal(PlaceBlockEvent.class, BlockEventHandler::onBlockPlace);
        this.getEventRegistry().registerGlobal(BreakBlockEvent.class, BlockEventHandler::onBlockBreak);

        System.out.println("[ExaltedMachinery] Registered block placement/break event handlers");
        System.out.println("[ExaltedMachinery] Setup complete!");
    }

    @Override
    protected void start() {
        super.start();

        // Initialize MachineManager with plugin init
        MachineManager.initialize(this.pluginInit);

        // Start machine tick system
        startTickSystem();

        System.out.println("[ExaltedMachinery] Started - EM Energy System initialized");
        System.out.println("[ExaltedMachinery] Machine tick system started");
    }

    /**
     * Starts the machine tick system that updates all machines every tick.
     */
    private void startTickSystem() {
        // Create a timer that runs every 50ms (20 ticks/second, like Minecraft)
        tickTimer = new Timer("ExaltedMachinery-TickSystem", true);
        tickTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    MachineManager.getInstance().tick();
                } catch (Exception e) {
                    System.err.println("[ExaltedMachinery] Error in tick system: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }, 0, 50); // 0ms delay, 50ms period (20 TPS)
    }

    @Override
    protected void shutdown() {
        // Stop tick system
        if (tickTimer != null) {
            tickTimer.cancel();
            tickTimer = null;
        }

        // Save all machine data before shutdown
        if (MachineManager.getInstance() != null) {
            MachineManager.getInstance().saveAllMachines();
            // Clear all machines
            MachineManager.getInstance().clear();
        }

        super.shutdown();
        System.out.println("[ExaltedMachinery] Shut down - All data saved");
    }

    /**
     * Gets the plugin instance.
     * @return The ExaltedMachinery plugin instance
     */
    public static ExaltedMachinery getInstance() {
        return instance;
    }

    /**
     * Gets the plugin init object.
     * @return The JavaPluginInit object
     */
    public JavaPluginInit getPluginInit() {
        return pluginInit;
    }
}
