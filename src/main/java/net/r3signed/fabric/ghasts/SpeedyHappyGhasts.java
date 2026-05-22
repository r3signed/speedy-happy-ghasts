package net.r3signed.fabric.ghasts;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.r3signed.fabric.ghasts.events.HeldItemChangeEvent;
import net.r3signed.fabric.ghasts.mc.extensions.HappyGhastExt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SpeedyHappyGhasts implements ModInitializer {
	public static final String MOD_ID = "speed-happy-ghasts";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Handle speed increases
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack itemStack = player.getItemInHand(hand);
			if (
					itemStack.is(Items.WARPED_FUNGUS_ON_A_STICK)
					&& player.getVehicle() instanceof HappyGhast ghast
					&& ghast.getControllingPassenger() == player
			) {
				((HappyGhastExt) ghast).cycleSpeed();
				float multiplier = ((HappyGhastExt) ghast).getSpeedMultiplier();
				player.sendOverlayMessage(Component.literal(
						"§aYour Happy Ghast is now travelling at §e" + multiplier + "x §aspeed!"
				));
				return InteractionResult.SUCCESS;
			}

			return InteractionResult.PASS;
        });

		// Handle feeding
		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			ItemStack itemStack = player.getItemInHand(hand);
			if (entity instanceof HappyGhast ghast && itemStack.is(Items.CAKE) && itemStack.getCount() > 0) {
				boolean success = ((HappyGhastExt) ghast).feedCake();
				if (success && !player.isCreative()) {
					itemStack.shrink(1);
				} else {
					player.sendOverlayMessage(Component.literal(
							"§cYour Happy Ghast has already been fed enough cake!"
					));
				}
				return InteractionResult.SUCCESS;
			}

			return InteractionResult.PASS;
		});

		// Handle stowing Warped Fungus on a Stick
		HeldItemChangeEvent.EVENT.register((player, hand, oldStack, newStack) -> {
			if (
					oldStack.is(Items.WARPED_FUNGUS_ON_A_STICK)
					&& !newStack.is(Items.WARPED_FUNGUS_ON_A_STICK)
					&& player.getVehicle() instanceof HappyGhast ghast
					&& ghast.getControllingPassenger() == player
			) {
				InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
				if (!player.getItemInHand(otherHand).is(Items.WARPED_FUNGUS_ON_A_STICK)) {
					((HappyGhastExt) ghast).removeSpeed();
				}
			}
		});

		LOGGER.info("Speedy Happy Ghasts loaded!");
	}
}