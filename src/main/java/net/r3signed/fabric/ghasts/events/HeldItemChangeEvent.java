package net.r3signed.fabric.ghasts.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface HeldItemChangeEvent {

    Event<HeldItemChangeEvent> EVENT = EventFactory.createArrayBacked(
            HeldItemChangeEvent.class,
            listeners -> (player, hand, oldStack, newStack) -> {
                for (HeldItemChangeEvent listener : listeners) {
                    listener.onHeldItemChange(player, hand, oldStack, newStack);
                }
            }
    );

    /**
     * Called when a player changes the item in their main-hand or off-hand.
     *
     * @param player The player whose held item changed
     * @param hand The hand that changed
     * @param oldStack The item that was previously held
     * @param newStack The item now held
     */
    void onHeldItemChange(Player player, InteractionHand hand, ItemStack  oldStack, ItemStack newStack);
}
