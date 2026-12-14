package com.skd.enchantersbench.api.event;

import java.util.List;

import com.skd.enchantersbench.client.gui.AdvancedTableScreen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.network.chat.Component;

/**
 * This event is fired on the client when the info box to the left of the advanced table GUI is rendered. It can be used
 * to add content to or remove content from this box.
 */
@Environment(EnvType.CLIENT)
public class InfoBoxEvent {

    @FunctionalInterface
    public interface Listener {

        void onInfoBox(InfoBoxEvent event);
    }

    public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
            listeners -> event -> {

                for (Listener listener : listeners) {

                    listener.onInfoBox(event);
                }
            });

    private final AdvancedTableScreen gui;
    private final List<Component> info;

    public InfoBoxEvent(AdvancedTableScreen gui, List<Component> info) {

        this.gui = gui;
        this.info = info;
    }

    public AdvancedTableScreen getGui() {

        return this.gui;
    }

    public List<Component> getInfo() {

        return this.info;
    }
}
