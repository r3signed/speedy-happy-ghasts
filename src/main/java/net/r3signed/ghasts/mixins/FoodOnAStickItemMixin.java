package net.r3signed.ghasts.mixins;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FoodOnAStickItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.r3signed.ghasts.GhastActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FoodOnAStickItem.class)
public class FoodOnAStickItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void speedyHappyGhasts$use(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        // Item.use is shared by both loaders, so no loader event is needed
        if (player.getItemInHand(hand).is(Items.WARPED_FUNGUS_ON_A_STICK)
                && player.getVehicle() instanceof HappyGhast ghast
                && ghast.getControllingPassenger() == player) {
            if (!level.isClientSide()) {
                GhastActions.useStick(player, ghast);
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
