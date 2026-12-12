package com.capoeira.client;

import com.capoeira.AnimPayload;
import com.capoeira.CapoeiraMod;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.enums.PlayState;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public class CapoeiraClient implements ClientModInitializer {
	public static final Identifier LAYER_ID = Identifier.fromNamespaceAndPath(CapoeiraMod.MOD_ID, "combat");

	@Override
	public void onInitializeClient() {
		// One animation layer per player; high priority = important gameplay animation.
		PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER_ID, 1500,
				player -> new PlayerAnimationController(player, (controller, state, animSetter) -> PlayState.STOP));

		ClientPlayNetworking.registerGlobalReceiver(AnimPayload.TYPE, (payload, context) -> {
			Entity e = context.player().level().getEntity(payload.entityId());
			if (e instanceof AbstractClientPlayer p) {
				PlayerAnimationController c = (PlayerAnimationController) PlayerAnimationAccess.getPlayerAnimationLayer(p, LAYER_ID);
				if (c != null) {
					c.triggerAnimation(Identifier.fromNamespaceAndPath(CapoeiraMod.MOD_ID, payload.anim()));
				}
			}
		});
	}
}
