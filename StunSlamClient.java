package com.example.stunslamclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/**
 * Client-side "stun slam" helper.
 *
 * When you left-click a player who is blocking with a shield while holding a mace,
 * the mod briefly switches to an axe from your hotbar, sends the attack (so the
 * server sees an axe hit and disables the shield), then switches back to the mace.
 * Swing the mace again afterwards for the slam while the shield is down.
 */
public class StunSlamClient implements ClientModInitializer {
	private static boolean swapping = false;

	@Override
	public void onInitializeClient() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (swapping || !level.isClientSide() || hand != InteractionHand.MAIN_HAND) {
				return InteractionResult.PASS;
			}

			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null || mc.gameMode == null || mc.getConnection() == null || player != mc.player) {
				return InteractionResult.PASS;
			}
			if (player.isSpectator() || !player.getMainHandItem().is(Items.MACE)) {
				return InteractionResult.PASS;
			}
			if (!(entity instanceof Player target) || !target.isBlocking()) {
				return InteractionResult.PASS;
			}

			Inventory inventory = player.getInventory();
			int original = inventory.getSelectedSlot();
			int axeSlot = -1;
			for (int i = 0; i < 9; i++) {
				if (inventory.getItem(i).is(ItemTags.AXES)) {
					axeSlot = i;
					break;
				}
			}
			if (axeSlot < 0) {
				return InteractionResult.PASS;
			}

			swapping = true;
			try {
				// Switch to the axe and tell the server before the attack goes out.
				inventory.setSelectedSlot(axeSlot);
				mc.getConnection().send(new ServerboundSetCarriedItemPacket(axeSlot));

				// Real attack, now made with the axe in hand.
				mc.gameMode.attack(player, entity);

				// Switch straight back to the mace.
				inventory.setSelectedSlot(original);
				mc.getConnection().send(new ServerboundSetCarriedItemPacket(original));
			} finally {
				swapping = false;
			}

			// Cancel the original mace attack; the axe hit replaced it.
			return InteractionResult.FAIL;
		});
	}
}
