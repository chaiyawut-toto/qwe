package com.capoeira;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class CapoeiraNet {
	private CapoeiraNet() {}

	/** Tell every client that can see this player (and the player) to play the animation. */
	public static void play(Player player, String anim) {
		if (!(player instanceof ServerPlayer sp)) {
			return;
		}
		AnimPayload payload = new AnimPayload(sp.getId(), anim);
		ServerPlayNetworking.send(sp, payload);
		for (ServerPlayer other : PlayerLookup.tracking(sp)) {
			ServerPlayNetworking.send(other, payload);
		}
	}
}
