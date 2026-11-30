package com.example.arcaneascension.ability;

import com.example.arcaneascension.capability.PlayerPowerCapability;
import com.example.arcaneascension.power.PowerType;
import com.example.arcaneascension.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.List;

public class AbilityExecutor {

    public static void executeSelected(ServerPlayer player) {
        PlayerPowerCapability.get(player).ifPresent(cap -> {
            PowerType power = cap.getActivePower();
            if (power == PowerType.NONE) {
                player.displayClientMessage(Component.literal("§7У вас нет активной способности. Выпейте зелье силы!"), true);
                return;
            }
            if (cap.getCooldownTicksRemaining() > 0) {
                float sec = cap.getCooldownTicksRemaining() / 20.0f;
                player.displayClientMessage(Component.literal(String.format("§cПерезарядка: %.1fс", sec)), true);
                return;
            }

            PowerType.AbilitySpec spec = power.getAbility(cap.getSelectedAbilityIndex());
            if (spec == null) return;

            int level = cap.getLevel(power);
            ServerLevel world = player.serverLevel();

            // Rich spiral VFX around caster on every cast
            spawnCasterHelix(world, player.position().add(0, 1.0, 0), power.colorHex, 28, 1.35);

            switch (power) {
                case TELEKINESIS -> runTelekinesis(world, player, spec.id(), level);
                case PARKOUR -> runParkour(world, player, spec.id(), level);
                case MOB_FREEZE -> runMobFreeze(world, player, spec.id(), level);
                case PORTALS -> runPortals(world, player, spec.id(), level);
                case NECROMANCY -> runNecromancy(world, player, spec.id(), level);
                case LIGHTNING -> runLightning(world, player, spec.id(), level);
                case SUMMON_WEAPON -> runSummonWeapon(world, player, spec.id(), level);
                case TIME_SLOW -> runTimeSlow(world, player, spec.id(), level);
                default -> {}
            }

            int cdTicks = Math.round(spec.scaledCooldown(level) * 20.0f);
            cap.setCooldownTicks(cdTicks);
            cap.addXp(power, spec.xpGain());
            cap.syncToClient(player);
        });
    }

    private static void runTelekinesis(ServerLevel world, ServerPlayer player, String id, int lvl) {
        double radius = 6.0 + lvl * 0.5;
        List<LivingEntity> targets = nearbyHostiles(world, player, radius);
        Vec3 look = player.getLookAngle().normalize();

        switch (id) {
            case "tk_pull" -> {
                for (LivingEntity e : targets) {
                    Vec3 pull = player.position().add(look.scale(2.5)).subtract(e.position()).normalize().scale(1.1 + lvl * 0.08);
                    e.setDeltaMovement(pull.x, 0.55, pull.z);
                    e.hurtMarked = true;
                    spawnBeam(world, player.getEyePosition(), e.position().add(0, 1, 0), ParticleTypes.GLOW, 18);
                }
                world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.3f);
            }
            case "tk_slam" -> {
                for (LivingEntity e : targets) {
                    e.setDeltaMovement(e.getDeltaMovement().x, 1.15 + lvl * 0.06, e.getDeltaMovement().z);
                    e.hurtMarked = true;
                    e.hurt(player.damageSources().magic(), 5.0f + lvl * 1.2f);
                    spawnRing(world, e.position().add(0, 0.2, 0), 1.8, 24, ParticleTypes.CLOUD);
                }
                world.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8f, 1.4f);
            }
            case "tk_orbit" -> {
                for (int i = 0; i < targets.size(); i++) {
                    LivingEntity e = targets.get(i);
                    double angle = i * (Math.PI * 2 / Math.max(1, targets.size()));
                    Vec3 orbitPos = player.position().add(Math.cos(angle) * 3.2, 1.8, Math.sin(angle) * 3.2);
                    e.teleportTo(orbitPos.x, orbitPos.y, orbitPos.z);
                    e.setDeltaMovement(Vec3.ZERO);
                    e.hurt(player.damageSources().magic(), 4.0f + lvl);
                    spawnRing(world, player.position().add(0, 1.8, 0), 3.2, 36, ParticleTypes.END_ROD);
                }
            }
            case "tk_crush" -> {
                Vec3 center = player.position().add(look.scale(5.0));
                spawnRing(world, center.add(0, 1.0, 0), 2.5, 40, ParticleTypes.PORTAL);
                for (LivingEntity e : targets) {
                    e.hurt(player.damageSources().magic(), 8.0f + lvl * 1.6f);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60 + lvl * 10, 3));
                }
            }
            default -> {
                for (LivingEntity e : targets) {
                    Vec3 push = e.position().subtract(player.position()).normalize().scale(1.6 + lvl * 0.1);
                    e.setDeltaMovement(push.x, 0.6, push.z);
                    e.hurtMarked = true;
                }
                spawnRing(world, player.position().add(0, 0.5, 0), radius * 0.7, 36, ParticleTypes.SWEEP_ATTACK);
            }
        }
    }

    private static void runParkour(ServerLevel world, ServerPlayer player, String id, int lvl) {
        Vec3 look = player.getLookAngle();
        switch (id) {
            case "pk_dash" -> {
                Vec3 dir = new Vec3(look.x, 0.18, look.z).normalize().scale(1.85 + lvl * 0.12);
                player.setDeltaMovement(dir);
                player.hurtMarked = true;
                player.fallDistance = 0;
                spawnRing(world, player.position().add(0, 1.0, 0), 1.4, 24, ParticleTypes.CLOUD);
                world.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2f, 1.5f);
            }
            case "pk_vault" -> {
                player.setDeltaMovement(player.getDeltaMovement().x * 1.2, 1.15 + lvl * 0.08, player.getDeltaMovement().z * 1.2);
                player.hurtMarked = true;
                player.fallDistance = 0;
                spawnRing(world, player.position(), 2.2, 30, ParticleTypes.FIREWORK);
                world.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0f, 1.2f);
            }
            case "pk_blink" -> {
                double dist = 7.0 + lvl * 0.8;
                Vec3 target = player.position().add(look.normalize().scale(dist));
                spawnRing(world, player.position().add(0, 1.0, 0), 1.5, 24, ParticleTypes.PORTAL);
                player.teleportTo(target.x, target.y, target.z);
                player.fallDistance = 0;
                spawnRing(world, player.position().add(0, 1.0, 0), 1.8, 28, ParticleTypes.END_ROD);
                world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.1f);
            }
            case "pk_wall" -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100 + lvl * 20, 2 + lvl / 3));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 100 + lvl * 20, 2));
                spawnCasterHelix(world, player.position().add(0, 1.0, 0), 0x34D399, 40, 1.6);
            }
            default -> {
                player.setDeltaMovement(look.x * 1.2, -1.6, look.z * 1.2);
                player.hurtMarked = true;
                player.fallDistance = 0;
                for (LivingEntity e : nearbyHostiles(world, player, 4.5)) {
                    e.hurt(player.damageSources().playerAttack(player), 6.0f + lvl * 1.3f);
                }
                spawnRing(world, player.position().add(0, 0.2, 0), 3.5, 36, ParticleTypes.EXPLOSION);
            }
        }
    }

    private static void runMobFreeze(ServerLevel world, ServerPlayer player, String id, int lvl) {
        double radius = 8.0 + lvl * 0.7;
        int duration = 80 + lvl * 15;
        spawnRing(world, player.position().add(0, 0.5, 0), radius, 54, ParticleTypes.SNOWFLAKE);
        world.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 0.7f);

        for (LivingEntity e : nearbyHostiles(world, player, radius)) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 10));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 5));
            e.setDeltaMovement(Vec3.ZERO);
            e.hurtMarked = true;
            if (e instanceof Mob mob) {
                mob.setNoAi(true);
            }
            spawnRing(world, e.position().add(0, 1.0, 0), 1.2, 20, ParticleTypes.SNOWFLAKE);
            if ("mf_shatter".equals(id)) {
                e.hurt(player.damageSources().freeze(), 7.0f + lvl * 1.4f);
                world.sendParticles(ParticleTypes.ITEM_SNOWBALL, e.getX(), e.getY() + 1.0, e.getZ(), 25, 0.5, 0.6, 0.5, 0.15);
            }
        }
    }

    private static void runPortals(ServerLevel world, ServerPlayer player, String id, int lvl) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 portalPos = player.position().add(look.scale(6.0 + lvl * 0.5));
        spawnRing(world, portalPos.add(0, 1.2, 0), 2.0, 40, ParticleTypes.PORTAL);
        world.playSound(null, BlockPos.containing(portalPos), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.8f, 1.4f);

        switch (id) {
            case "pt_step" -> {
                spawnRing(world, player.position().add(0, 1.0, 0), 1.6, 24, ParticleTypes.PORTAL);
                player.teleportTo(portalPos.x, portalPos.y, portalPos.z);
                spawnRing(world, player.position().add(0, 1.0, 0), 1.8, 28, ParticleTypes.DRAGON_BREATH);
            }
            case "pt_vortex" -> {
                for (LivingEntity e : nearbyHostiles(world, player, 8.0)) {
                    Vec3 pull = portalPos.subtract(e.position()).normalize().scale(0.95);
                    e.setDeltaMovement(pull.x, 0.35, pull.z);
                    e.hurtMarked = true;
                    e.hurt(player.damageSources().magic(), 4.5f + lvl);
                }
            }
            case "pt_beam" -> {
                spawnBeam(world, player.getEyePosition(), portalPos.add(0, 1.2, 0), ParticleTypes.DRAGON_BREATH, 36);
                for (LivingEntity e : nearbyHostiles(world, player, 9.0)) {
                    e.hurt(player.damageSources().magic(), 8.5f + lvl * 1.5f);
                }
            }
            case "pt_swap" -> {
                nearbyHostiles(world, player, 10.0).stream()
                        .min(Comparator.comparingDouble(player::distanceToSqr))
                        .ifPresent(target -> {
                            Vec3 pPos = player.position();
                            Vec3 tPos = target.position();
                            player.teleportTo(tPos.x, tPos.y, tPos.z);
                            target.teleportTo(pPos.x, pPos.y, pPos.z);
                        });
            }
            default -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120 + lvl * 15, 2));
                spawnRing(world, player.position().add(0, 1.2, 0), 3.5, 44, ParticleTypes.PORTAL);
            }
        }
    }

    private static void runNecromancy(ServerLevel world, ServerPlayer player, String id, int lvl) {
        int count = switch (id) {
            case "nc_swarm" -> 3 + lvl / 2;
            case "nc_raise" -> 1 + lvl / 4;
            default -> 0;
        };

        for (int i = 0; i < count; i++) {
            Skeleton skel = EntityType.SKELETON.create(world);
            if (skel != null) {
                double angle = i * (Math.PI * 2 / Math.max(1, count));
                double sx = player.getX() + Math.cos(angle) * 2.5;
                double sz = player.getZ() + Math.sin(angle) * 2.5;
                skel.moveTo(sx, player.getY(), sz, player.getYRot(), 0);
                skel.setCustomName(Component.literal("§5Страж " + player.getName().getString()));
                skel.setCustomNameVisible(true);
                world.addFreshEntity(skel);
                spawnRing(world, skel.position().add(0, 0.5, 0), 1.5, 24, ParticleTypes.SOUL_FIRE_FLAME);
            }
        }

        if ("nc_drain".equals(id) || "nc_nova".equals(id)) {
            float totalHeal = 0;
            for (LivingEntity e : nearbyHostiles(world, player, 7.0 + lvl * 0.5)) {
                e.hurt(player.damageSources().wither(), 6.0f + lvl * 1.3f);
                spawnBeam(world, e.position().add(0, 1, 0), player.getEyePosition(), ParticleTypes.SOUL, 16);
                totalHeal += 2.0f;
            }
            if (totalHeal > 0) player.heal(Math.min(10.0f, totalHeal));
            spawnRing(world, player.position().add(0, 0.6, 0), 4.5, 40, ParticleTypes.SOUL_FIRE_FLAME);
        }
        world.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.5f, 1.4f);
    }

    private static void runLightning(ServerLevel world, ServerPlayer player, String id, int lvl) {
        double radius = 7.0 + lvl * 0.6;
        List<LivingEntity> targets = nearbyHostiles(world, player, radius);
        int strikes = switch (id) {
            case "lt_tempest" -> Math.min(8, 3 + lvl / 2);
            case "lt_chain" -> Math.min(5, 2 + lvl / 3);
            default -> 1;
        };

        if (targets.isEmpty()) {
            Vec3 hitPos = player.position().add(player.getLookAngle().scale(6.0));
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(world);
            if (bolt != null) {
                bolt.moveTo(hitPos);
                world.addFreshEntity(bolt);
            }
        } else {
            for (int i = 0; i < Math.min(strikes, targets.size()); i++) {
                LivingEntity t = targets.get(i);
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(world);
                if (bolt != null) {
                    bolt.moveTo(t.position());
                    world.addFreshEntity(bolt);
                }
                t.hurt(player.damageSources().lightningBolt(), 7.0f + lvl * 1.5f);
                spawnRing(world, t.position().add(0, 0.3, 0), 2.0, 24, ParticleTypes.ELECTRIC_SPARK);
            }
        }
        if ("lt_overdrive".equals(id)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100 + lvl * 15, 2));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100 + lvl * 15, 2));
        }
        world.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.2f, 1.1f);
    }

    private static void runSummonWeapon(ServerLevel world, ServerPlayer player, String id, int lvl) {
        ItemStack weapon = switch (id) {
            case "sw_halberd" -> new ItemStack(ModItems.STORM_HALBERD.get());
            case "sw_scythe" -> new ItemStack(ModItems.VOID_SCYTHE.get());
            default -> new ItemStack(ModItems.ASTRAL_BLADE.get());
        };
        weapon.enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, Math.min(5, 1 + lvl / 2));

        if (!player.getInventory().add(weapon)) {
            player.drop(weapon, false);
        }

        if ("sw_rain".equals(id)) {
            for (LivingEntity e : nearbyHostiles(world, player, 8.0)) {
                e.hurt(player.damageSources().playerAttack(player), 8.0f + lvl * 1.6f);
                world.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + 1.2, e.getZ(), 20, 0.6, 0.8, 0.6, 0.2);
            }
        }
        spawnRing(world, player.position().add(0, 1.0, 0), 2.0, 32, ParticleTypes.SWEEP_ATTACK);
        world.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.9f, 1.3f);
    }

    private static void runTimeSlow(ServerLevel world, ServerPlayer player, String id, int lvl) {
        double radius = 8.5 + lvl * 0.7;
        int dur = 100 + lvl * 20;
        spawnRing(world, player.position().add(0, 1.0, 0), radius, 56, ParticleTypes.ENCHANT);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 2));
        for (LivingEntity e : nearbyHostiles(world, player, radius)) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, dur, 4));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, dur, 2));
            e.setDeltaMovement(e.getDeltaMovement().scale(0.15));
            e.hurtMarked = true;
            spawnRing(world, e.position().add(0, 0.8, 0), 1.4, 20, ParticleTypes.ENCHANT);
        }
        if ("ts_rewind".equals(id)) {
            player.heal(6.0f + lvl);
            spawnCasterHelix(world, player.position().add(0, 1.0, 0), 0x2DD4BF, 36, 1.5);
        }
        world.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 0.75f);
    }

    private static List<LivingEntity> nearbyHostiles(ServerLevel world, Player player, double radius) {
        AABB box = player.getBoundingBox().inflate(radius);
        return world.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
    }

    public static void spawnRing(ServerLevel world, Vec3 center, double radius, int points, net.minecraft.core.particles.ParticleOptions particle) {
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2 * i) / points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            world.sendParticles(particle, x, center.y, z, 1, 0, 0, 0, 0.01);
        }
    }

    public static void spawnBeam(ServerLevel world, Vec3 start, Vec3 end, net.minecraft.core.particles.ParticleOptions particle, int steps) {
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3 p = start.lerp(end, t);
            world.sendParticles(particle, p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.01);
        }
    }

    public static void spawnCasterHelix(ServerLevel world, Vec3 base, int rgbHex, int points, double radius) {
        float r = ((rgbHex >> 16) & 0xFF) / 255.0f;
        float g = ((rgbHex >> 8) & 0xFF) / 255.0f;
        float b = (rgbHex & 0xFF) / 255.0f;
        DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), 1.35f);
        for (int i = 0; i < points; i++) {
            double frac = (double) i / points;
            double angle = frac * Math.PI * 4.0;
            double x = base.x + Math.cos(angle) * radius;
            double y = base.y - 0.8 + frac * 2.2;
            double z = base.z + Math.sin(angle) * radius;
            world.sendParticles(dust, x, y, z, 1, 0, 0, 0, 0);
        }
    }
}
