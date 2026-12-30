package net.r3signed.ghasts;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.r3signed.ghasts.mc.extensions.HappyGhastExt;

/** Loader-independent handling of player actions. Server side only. */
public final class GhastActions {
	private GhastActions() {}

	public static void useStick(Player player, HappyGhast ghast) {
		HappyGhastExt ext = (HappyGhastExt) ghast;
		if (ext.getCakesFed() <= 0) {
			overlay(player, "§cFeed your Happy Ghast some cake first!");
			return;
		}
		ext.cycleSpeed();
		overlay(player, "§aYour Happy Ghast is now travelling at §e" + ext.getSpeedMultiplier() + "x §aspeed!");
	}

	public static void feedCake(Player player, HappyGhast ghast, ItemStack cake) {
		if (((HappyGhastExt) ghast).feedCake()) {
			if (!player.isCreative()) {
				cake.shrink(1);
			}
		} else {
			overlay(player, "§cYour Happy Ghast has already been fed enough cake!");
		}
	}

	private static void overlay(Player player, String text) {
		//? if >=26.1 {
		player.sendOverlayMessage(Component.literal(text));
		//?} else {
		/*player.displayClientMessage(Component.literal(text), true);
		*///?}
	}
}
