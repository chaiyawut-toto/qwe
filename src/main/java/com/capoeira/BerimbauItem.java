package com.capoeira;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Berimbau: right-click to perform Capoeira moves in a combo chain.
 * Chain: Ginga -> Meia-lua de compasso -> Armada -> Rasteira -> Martelo (then loops).
 * Sneak + right-click: Au (cartwheel evade).
 */
public class BerimbauItem extends Item {
	private static final int COMBO_WINDOW_TICKS = 50;
	private static final Map<UUID, long[]> STATE = new HashMap<>(); // [stage, lastTick, side]

	public BerimbauItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel sl)) {
			return InteractionResult.SUCCESS;
		}

		long now = sl.getGameTime();
		long[] st = STATE.computeIfAbsent(player.getUUID(), k -> new long[] { 0, 0, 1 });
		if (now - st[1] > COMBO_WINDOW_TICKS) {
			st[0] = 0;
		}

		int cooldown = 10;
		if (player.isShiftKeyDown()) {
			au(sl, player);
			cooldown = 30;
		} else {
			switch ((int) st[0]) {
				case 0 -> ginga(sl, player, (int) st[2]);
				case 1 -> hit(sl, player, 3.2, 0.3, 6.0f, 0.7, 0, "meia_lua");
				case 2 -> armada(sl, player);
				case 3 -> rasteira(sl, player);
				default -> martelo(sl, player);
			}
			st[2] = -st[2];
			st[0] = (st[0] + 1) % 5;
			if (st[0] == 0) {
				cooldown = 24;
			}
		}
		st[1] = now;

		player.getCooldowns().addCooldown(player.getItemInHand(hand), cooldown);
		return InteractionResult.SUCCESS;
	}

	// ---------- moves ----------

	/** Ginga: rhythmic side-step that also works as a dodge (brief resistance). */
	private void ginga(ServerLevel sl, Player p, int side) {
		CapoeiraNet.play(p, "ginga");
		Vec3 look = flat(p.getLookAngle());
		Vec3 right = new Vec3(-look.z, 0, look.x);
		p.setDeltaMovement(right.scale(0.85 * side).add(0, 0.12, 0));
		sync(p);
		p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 12, 1));
		sound(sl, p, 1.4f);
	}

	/** Meia-lua de compasso / Martelo style frontal kick. */
	private void hit(ServerLevel sl, Player p, double range, double minDot, float dmg, double kb, int slowTicks, String anim) {
		CapoeiraNet.play(p, anim);
		Vec3 look = flat(p.getLookAngle());
		p.setDeltaMovement(p.getDeltaMovement().add(look.scale(0.25)));
		sync(p);
		swing(sl, p, look, 1.6);
		for (LivingEntity t : targets(sl, p, range)) {
			Vec3 to = flat(t.position().subtract(p.position()));
			if (to.dot(look) >= minDot) {
				strike(sl, p, t, dmg, kb, look, slowTicks);
			}
		}
		sound(sl, p, 1.0f);
	}

	/** Armada: spinning back-kick, 360° area hit. */
	private void armada(ServerLevel sl, Player p) {
		CapoeiraNet.play(p, "armada");
		Vec3 pos = p.position();
		for (int i = 0; i < 12; i++) {
			double a = i * Math.PI / 6;
			sl.sendParticles(ParticleTypes.SWEEP_ATTACK, pos.x + Math.cos(a) * 1.8, pos.y + 1.0, pos.z + Math.sin(a) * 1.8, 1, 0, 0, 0, 0);
		}
		for (LivingEntity t : targets(sl, p, 3.2)) {
			Vec3 away = flat(t.position().subtract(p.position()));
			strike(sl, p, t, 7.0f, 0.9, away, 0);
		}
		sound(sl, p, 0.8f);
	}

	/** Rasteira: low sweep that trips enemies (slowness). */
	private void rasteira(ServerLevel sl, Player p) {
		CapoeiraNet.play(p, "rasteira");
		Vec3 look = flat(p.getLookAngle());
		swing(sl, p, look, 0.3);
		for (LivingEntity t : targets(sl, p, 3.0)) {
			Vec3 to = flat(t.position().subtract(p.position()));
			if (to.dot(look) >= 0.0) {
				strike(sl, p, t, 4.0f, 0.3, look, 60);
				t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
			}
		}
		sound(sl, p, 1.2f);
	}

	/** Martelo: powerful high kick finisher. */
	private void martelo(ServerLevel sl, Player p) {
		hit(sl, p, 3.6, 0.5, 9.0f, 1.3, 0, "martelo");
	}

	/** Au: cartwheel, jumps backward away from danger. */
	private void au(ServerLevel sl, Player p) {
		CapoeiraNet.play(p, "au");
		Vec3 look = flat(p.getLookAngle());
		p.setDeltaMovement(look.scale(-0.9).add(0, 0.35, 0));
		sync(p);
		p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 16, 2));
		sound(sl, p, 1.6f);
	}

	// ---------- helpers ----------

	private static void strike(ServerLevel sl, Player p, LivingEntity t, float dmg, double kb, Vec3 dir, int slowTicks) {
		t.hurtServer(sl, sl.damageSources().playerAttack(p), dmg);
		t.setDeltaMovement(t.getDeltaMovement().add(dir.x * kb * 0.6, 0.25, dir.z * kb * 0.6));
		sync(t);
		if (slowTicks > 0) {
			t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, slowTicks, 2));
		}
		sl.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.5, t.getZ(), 8, 0.3, 0.3, 0.3, 0.1);
	}

	private static List<LivingEntity> targets(ServerLevel sl, Player p, double r) {
		return sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r, 1.0, r),
				e -> e != p && e.isAlive() && e.distanceTo(p) <= r);
	}

	private static void swing(ServerLevel sl, Player p, Vec3 look, double height) {
		Vec3 c = p.position().add(look.scale(1.5)).add(0, height, 0);
		sl.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y, c.z, 1, 0, 0, 0, 0);
	}

	/** Push the entity's new velocity to every client that can see it. */
	private static void sync(Entity e) {
		ClientboundSetEntityMotionPacket pkt = new ClientboundSetEntityMotionPacket(e);
		if (e instanceof ServerPlayer self) {
			self.connection.send(pkt);
		}
		for (ServerPlayer other : PlayerLookup.tracking(e)) {
			other.connection.send(pkt);
		}
	}

	private static void sound(ServerLevel sl, Player p, float pitch) {
		sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, pitch);
	}

	private static Vec3 flat(Vec3 v) {
		Vec3 f = new Vec3(v.x, 0, v.z);
		return f.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : f.normalize();
	}
}
