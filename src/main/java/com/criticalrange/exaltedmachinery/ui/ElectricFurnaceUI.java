package com.criticalrange.exaltedmachinery.ui;

import com.criticalrange.exaltedmachinery.blockstate.impl.ElectricFurnaceBlockState;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.bson.BsonInt32;

import javax.annotation.Nonnull;

/**
 * Custom UI Page for the Electric Furnace.
 * Displays energy level, processing progress, and item grids.
 */
public class ElectricFurnaceUI extends InteractiveCustomUIPage<ElectricFurnaceUI.Data> {

    // Block position tracking (passed via Data)
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;

    public ElectricFurnaceUI(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, Data.CODEC);
    }

    public ElectricFurnaceUI(@Nonnull PlayerRef playerRef, int x, int y, int z) {
        super(playerRef, CustomPageLifetime.CanDismiss, Data.CODEC);
        this.blockX = x;
        this.blockY = y;
        this.blockZ = z;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder uiCommandBuilder,
                      @Nonnull UIEventBuilder uiEventBuilder, @Nonnull Store<EntityStore> store) {
        // Load the UI file
        uiCommandBuilder.append("Electric_Furnace.ui");

        // Bind click events for buttons (if we add any)
        uiEventBuilder.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#CloseButton",
            EventData.of("Button", "Close"),
            false
        );

        // Initial data update
        updateMachineData(ref, store, uiCommandBuilder);
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull Data data) {
        super.handleDataEvent(ref, store, data);

        // Handle close button - just send update to close the UI
        if ("Close".equals(data.button)) {
            return;
        }

        // Always send update to prevent "Loading..." state
        UICommandBuilder commandBuilder = new UICommandBuilder();
        updateMachineData(ref, store, commandBuilder);
        sendUpdate(commandBuilder, new UIEventBuilder(), false);
    }

    private void updateMachineData(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, UICommandBuilder commandBuilder) {
        // For now, show default values since we don't have direct block access
        // In a full implementation, we'd track the open block and query its state

        commandBuilder.set("#EnergyLabel.Text", "Energy: 0 / 10000");
        commandBuilder.set("#EnergyBarFill.Anchor", "(Width: 0, Height: 8)");
        commandBuilder.set("#ProgressBarFill.Anchor", "(Width: 0, Height: 17)");
        commandBuilder.set("#StatusLabel.Text", "Idle - Custom UI");
        commandBuilder.set("#StatusLabel.Style", "(FontSize: 10, TextColor: #888888, HorizontalAlignment: Center)");
    }

    /**
     * Data class for UI events from client to server.
     */
    public static class Data {
        public static final String KEY_BUTTON = "Button";

        public static final BuilderCodec<Data> CODEC = BuilderCodec.builder(Data.class, Data::new)
            .addField(new KeyedCodec<>(KEY_BUTTON, Codec.STRING),
                (data, value) -> data.button = value,
                data -> data.button)
            .build();

        private String button;
    }
}
