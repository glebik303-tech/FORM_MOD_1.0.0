package com.formmod.server;

import com.formmod.Ability;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Ни одна способность не ломает блоки. */
public class Abilities {
    private static class Hole {
        final ServerPlayer owner;
        final ServerLevel level;
        final Vec3 pos;
        int age;
        Hole(ServerPlayer owner, Vec3 pos) {
            this.owner = owner;
            this.level = owner.serverLevel();
            this.pos = pos;
        }
    }

    private static final List<Hole> HOLES = new ArrayList<>();

    static void clear() { HOLES.clear(); }

    static void use(ServerPlayer player, Ability ability) {
        switch (ability) {
            case BLADE -> blade(player);
            case GOLEM -> golem(player);
            case CANNON -> cannon(player);
            case VINE -> vine(player);
            case VOID -> voidHand(player);
        }
    }

    private static List<LivingEntity> targets(ServerPlayer player, ServerLevel level, AABB box) {
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive()
                && !e.isSpectator()
                && !(e instanceof ArmorStand)
                && !(e instanceof TamableAnimal pet && pet.isOwnedBy(player))
                && !(e instanceof Player other && !player.canHarmPlayer(other)));
    }

    private static void sound(ServerPlayer p, SoundEvent sound, float pitch) {
        p.level().playSound(null, p.blockPosition(), sound, SoundSource.PLAYERS, 1.0F, pitch);
    }

    private static void particles(ServerLevel level, ParticleOptions type, Vec3 pos, int count, double spread) {
        level.sendParticles(type, pos.x, pos.y, pos.z, count, spread, spread, spread, 0.02);
    }

    private static void push(LivingEntity e, Vec3 motion) {
        e.setDeltaMovement(motion);
        e.hurtMarked = true;
    }

    /** Рывок вперёд с разрубом. */
    private static void blade(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        AABB path = player.getBoundingBox().expandTowards(look.scale(7)).inflate(1.2);
        for (LivingEntity e : targets(player, level, path)) {
            if (player.hasLineOfSight(e)) e.hurt(level.damageSources().playerAttack(player), 12);
        }
        push(player, new Vec3(look.x * 1.8, Math.max(0.25, look.y * 0.8), look.z * 1.8));
        for (int i = 1; i <= 6; i++) {
            particles(level, ParticleTypes.SWEEP_ATTACK, player.getEyePosition().add(look.scale(i)), 1, 0);
        }
        sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F);
    }

    /** Ударная волна: подбрасывает всех вокруг. */
    private static void golem(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (LivingEntity e : targets(player, level, player.getBoundingBox().inflate(6, 2, 6))) {
            e.hurt(level.damageSources().playerAttack(player), 10);
            Vec3 away = e.position().subtract(player.position()).normalize();
            push(e, new Vec3(away.x * 1.1, 0.9, away.z * 1.1));
        }
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            particles(level, ParticleTypes.EXPLOSION, player.position().add(Math.cos(a) * 4, 0.2, Math.sin(a) * 4), 1, 0);
        }
        sound(player, SoundEvents.IRON_GOLEM_ATTACK, 0.6F);
        sound(player, SoundEvents.GENERIC_EXPLODE, 1.2F);
    }

    /** Огненный луч на 24 блока. */
    private static void cannon(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        HitResult hit = player.pick(24, 0, false);
        double length = hit.getLocation().distanceTo(eye);
        Vec3 look = player.getLookAngle();
        List<LivingEntity> hitList = new ArrayList<>();
        for (double d = 1; d <= length; d += 0.5) {
            Vec3 point = eye.add(look.scale(d));
            particles(level, ParticleTypes.FLAME, point, 4, 0.15);
            for (LivingEntity e : targets(player, level, new AABB(point, point).inflate(0.8))) {
                if (!hitList.contains(e)) hitList.add(e);
            }
        }
        for (LivingEntity e : hitList) {
            e.setSecondsOnFire(6);
            e.hurt(level.damageSources().playerAttack(player), 14);
        }
        particles(level, ParticleTypes.EXPLOSION, hit.getLocation(), 3, 0.5);
        sound(player, SoundEvents.BLAZE_SHOOT, 0.7F);
    }

    /** Притягивает моба в прицеле, а если моба нет - подтягивает тебя к блоку. */
    private static void vine(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        for (LivingEntity e : targets(player, level, player.getBoundingBox().inflate(20))) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
            if (to.length() <= 20 && to.normalize().dot(look) > 0.96 && player.hasLineOfSight(e)
                    && (best == null || e.distanceToSqr(player) < best.distanceToSqr(player))) {
                best = e;
            }
        }
        Vec3 end;
        if (best != null) {
            end = best.getBoundingBox().getCenter();
            Vec3 pull = player.position().subtract(best.position());
            best.hurt(level.damageSources().playerAttack(player), 5);
            best.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            push(best, pull.scale(0.18).add(0, 0.35, 0));
        } else {
            HitResult hit = player.pick(24, 0, false);
            if (hit.getType() == HitResult.Type.MISS) return;
            end = hit.getLocation();
            push(player, end.subtract(player.position()).scale(0.17).add(0, 0.35, 0));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0));
        }
        Vec3 line = end.subtract(eye);
        for (int i = 1; i <= 30; i++) {
            particles(level, ParticleTypes.HAPPY_VILLAGER, eye.add(line.scale(i / 30.0)), 2, 0.05);
        }
        sound(player, SoundEvents.FISHING_BOBBER_THROW, 0.6F);
    }

    /** УЛЬТА: чёрная дыра на 4 секунды, потом взрыв. */
    private static void voidHand(ServerPlayer player) {
        Vec3 point = player.pick(20, 0, false).getLocation().add(0, 1.5, 0);
        HOLES.add(new Hole(player, point));
        sound(player, SoundEvents.WARDEN_SONIC_BOOM, 0.6F);
    }

    static void tickVoids() {
        Iterator<Hole> it = HOLES.iterator();
        while (it.hasNext()) {
            Hole h = it.next();
            if (h.owner.hasDisconnected()) { it.remove(); continue; }
            h.age++;
            List<LivingEntity> near = targets(h.owner, h.level, new AABB(h.pos, h.pos).inflate(10));
            particles(h.level, ParticleTypes.PORTAL, h.pos, 60, 1.5);
            particles(h.level, ParticleTypes.SQUID_INK, h.pos, 12, 0.3);
            if (h.age < 80) {
                for (LivingEntity e : near) {
                    Vec3 pull = h.pos.subtract(e.getBoundingBox().getCenter());
                    push(e, pull.normalize().scale(Math.min(0.55, pull.length() * 0.2)));
                }
            } else {
                for (LivingEntity e : near) {
                    e.hurt(h.level.damageSources().indirectMagic(h.owner, h.owner), 30);
                }
                particles(h.level, ParticleTypes.EXPLOSION_EMITTER, h.pos, 2, 1);
                h.level.playSound(null, h.pos.x, h.pos.y, h.pos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.0F, 0.5F);
                it.remove();
            }
        }
    }
}
