package net.r3signed.fabric.ghasts.mixins;

import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.r3signed.fabric.ghasts.events.HeldItemChangeEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public class InventoryMixin {
    @Shadow
    @Final
    private NonNullList<ItemStack> items;
    @Shadow
    private int selected;
    @Shadow
    @Final
    public Player player;

    /**
     * Detects main-hand item changes when a player scrolls
     * or uses a hotkey.
     */
    @Inject(
            method = "setSelectedSlot",
            at = @At("HEAD")
    )
    private void speedyHappyGhasts$onSetSelectedSlot(int selected, CallbackInfo ci) {
        Inventory self = (Inventory) (Object) this;
        if (selected == self.getSelectedSlot()) {
            return;
        }

        ItemStack oldStack = self.getSelectedItem();
        ItemStack newStack = self.getItem(selected);

        if (!ItemStack.isSameItem(oldStack, newStack)) {
            HeldItemChangeEvent.EVENT.invoker().onHeldItemChange(player, InteractionHand.MAIN_HAND,  oldStack, newStack);
        }
    }

    /**
     * Detects item changes when a stack is directly applied to
     * a slot. Covers the main-hand and off-hand.
     */
    @Inject(
            method = "setItem",
            at = @At("HEAD")
    )
    private void speedyHappyGhasts$onSetItem(int slot, ItemStack itemStack, CallbackInfo ci) {
        Inventory self = (Inventory) (Object) this;
        InteractionHand hand;
        ItemStack oldStack;

        if (slot == Inventory.SLOT_OFFHAND) {
            hand = InteractionHand.OFF_HAND;
            oldStack = self.getItem(Inventory.SLOT_OFFHAND);
        } else if (slot == self.getSelectedSlot()) {
            oldStack = self.getSelectedItem();
            hand = InteractionHand.MAIN_HAND;
        } else {
            return;
        }

        if (ItemStack.isSameItem(oldStack, itemStack)) {
            HeldItemChangeEvent.EVENT.invoker().onHeldItemChange(player, hand, oldStack, itemStack);
        }
    }
}
