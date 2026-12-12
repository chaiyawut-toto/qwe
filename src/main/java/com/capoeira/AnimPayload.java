package com.capoeira;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server -> client: "player with entityId should play animation anim". */
public record AnimPayload(int entityId, String anim) implements CustomPacketPayload {
	public static final Type<AnimPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(CapoeiraMod.MOD_ID, "play_anim"));

	public static final StreamCodec<RegistryFriendlyByteBuf, AnimPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, AnimPayload::entityId,
			ByteBufCodecs.STRING_UTF8, AnimPayload::anim,
			AnimPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
