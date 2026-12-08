package com.example.stunslam;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Weapon;

public class StunSlam implements ModInitializer {
	/** How long a blocking shield stays disabled after a mace hit (axes use 5.0). */
	public static final float STUN_SECONDS = 5.0F;

	@Override
	public void onInitialize() {
		// Give the mace the same "disable blocking" ability the axe has,
		// while keeping its normal 2 durability loss per attack.
		DefaultItemComponentEvents.MODIFY.register(context ->
			context.modify(Items.MACE, builder ->
				builder.set(DataComponents.WEAPON, new Weapon(2, STUN_SECONDS))));
	}
}
