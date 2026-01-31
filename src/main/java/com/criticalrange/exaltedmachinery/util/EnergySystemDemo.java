package com.criticalrange.exaltedmachinery.util;

import com.criticalrange.exaltedmachinery.machines.generator.CoalGenerator;
import com.criticalrange.exaltedmachinery.machines.processing.ElectricFurnace;
import com.criticalrange.exaltedmachinery.network.cables.CopperCable;

/**
 * Demo class to test the energy system logic.
 * This demonstrates how generators, cables, and machines work together.
 */
public class EnergySystemDemo {
    
    /**
     * Runs a simulation of the energy system.
     * Generator → Cable → Furnace
     */
    public static void runSimulation() {
        System.out.println("=".repeat(60));
        System.out.println("EXALTED MACHINERY - Energy System Demo");
        System.out.println("=".repeat(60));
        
        // Create components
        CoalGenerator generator = new CoalGenerator();
        CopperCable cable = new CopperCable(0, 0, 1);
        ElectricFurnace furnace = new ElectricFurnace();
        
        System.out.println("\n[Setup] Created: Coal Generator, Copper Cable, Electric Furnace");
        
        // Start the generator burning coal (vanilla coal = 1600 ticks)
        generator.startBurning(1600);
        System.out.println("[Setup] Coal Generator started burning (1600 ticks of fuel)");
        
        // Start the furnace processing
        furnace.startProcessing();
        System.out.println("[Setup] Electric Furnace started processing");
        
        System.out.println("\n" + "-".repeat(60));
        System.out.println("Starting simulation... (50 ticks)");
        System.out.println("-".repeat(60) + "\n");
        
        // Simulate 50 ticks
        for (int tick = 1; tick <= 50; tick++) {
            // Tick the generator (generates energy)
            generator.tick();
            
            // Transfer energy from generator to cable
            if (generator.canExtract()) {
                int extracted = generator.extractEnergy(32, false);
                if (extracted > 0) {
                    cable.receiveEnergy(extracted, false);
                }
            }
            
            // Transfer energy from cable to furnace
            if (cable.canExtract() && furnace.canReceive()) {
                int cableEnergy = cable.extractEnergy(32, false);
                if (cableEnergy > 0) {
                    furnace.receiveEnergy(cableEnergy, false);
                }
            }
            
            // Tick the furnace (consumes energy and processes)
            furnace.tick();
            
            // Print status every 10 ticks
            if (tick % 10 == 0) {
                System.out.printf("Tick %2d: Generator[%5d/%5d EM, Burn:%4d] → Furnace[%4d/%4d EM, Process:%.1f%%]%n",
                    tick,
                    generator.getEnergyStored(), generator.getMaxEnergyStored(),
                    generator.getBurnTime(),
                    furnace.getEnergyStored(), furnace.getMaxEnergyStored(),
                    furnace.getProcessProgress() * 100
                );
            }
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Simulation Complete!");
        System.out.println("=".repeat(60));
        
        // Final status
        System.out.println("\n[Final Status]");
        System.out.println("  Generator:");
        System.out.println("    - Energy: " + generator.getEnergyStored() + "/" + generator.getMaxEnergyStored() + " EM");
        System.out.println("    - Burning: " + generator.isBurning());
        System.out.println("    - Fuel remaining: " + generator.getBurnTime() + " ticks");
        
        System.out.println("\n  Furnace:");
        System.out.println("    - Energy: " + furnace.getEnergyStored() + "/" + furnace.getMaxEnergyStored() + " EM");
        System.out.println("    - Processing: " + furnace.isProcessing());
        System.out.println("    - Progress: " + String.format("%.1f%%", furnace.getProcessProgress() * 100));
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Energy system working! ⚡");
        System.out.println("=".repeat(60));
    }
}
