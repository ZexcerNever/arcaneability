package com.example.arcaneascension.capability;

import com.example.arcaneascension.ArcaneAscensionMod;
import com.example.arcaneascension.network.ModNetwork;
import com.example.arcaneascension.network.SyncPowerPacket;
import com.example.arcaneascension.power.PowerType;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class PlayerPowerCapability implements INBTSerializable<CompoundTag> {
    public static final ResourceLocation ID = new ResourceLocation(ArcaneAscensionMod.MOD_ID, "player_power");
    public static final Capability<PlayerPowerCapability> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    private PowerType activePower = PowerType.NONE;
    private int selectedAbilityIndex = 0;
    private final Map<PowerType, Integer> xpMap = new EnumMap<>(PowerType.class);
    private int cooldownTicksRemaining = 0;
    private int cooldownTotalTicks = 1;

    public PlayerPowerCapability() {
        for (PowerType p : PowerType.values()) {
            xpMap.put(p, 0);
        }
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(PlayerPowerCapability.class);
    }

    public PowerType getActivePower() {
        return activePower;
    }

    public void setActivePower(PowerType power) {
        this.activePower = power;
        this.selectedAbilityIndex = 0;
        this.cooldownTicksRemaining = 0;
    }

    public int getSelectedAbilityIndex() {
        return selectedAbilityIndex;
    }

    public void cycleAbility(int delta) {
        if (activePower == PowerType.NONE || activePower.abilityCount() == 0) return;
        selectedAbilityIndex = Math.floorMod(selectedAbilityIndex + delta, activePower.abilityCount());
    }

    public int getXp(PowerType power) {
        return xpMap.getOrDefault(power, 0);
    }

    public int getLevel(PowerType power) {
        int xp = getXp(power);
        return Math.min(10, 1 + xp / 100);
    }

    public float getLevelProgress(PowerType power) {
        int xp = getXp(power);
        if (getLevel(power) >= 10) return 1.0f;
        return (xp % 100) / 100.0f;
    }

    public void addXp(PowerType power, int amount) {
        if (power == PowerType.NONE) return;
        int updated = Math.min(900, getXp(power) + amount);
        xpMap.put(power, updated);
    }

    public void setCooldownTicks(int ticks) {
        this.cooldownTotalTicks = Math.max(1, ticks);
        this.cooldownTicksRemaining = Math.max(0, ticks);
    }

    public int getCooldownTicksRemaining() {
        return cooldownTicksRemaining;
    }

    public float getCooldownRatio() {
        if (cooldownTicksRemaining <= 0) return 0f;
        return Math.min(1f, (float) cooldownTicksRemaining / (float) cooldownTotalTicks);
    }

    public void tickCooldown() {
        if (cooldownTicksRemaining > 0) {
            cooldownTicksRemaining--;
        }
    }

    public void syncToClient(ServerPlayer player) {
        ModNetwork.sendToPlayer(player, new SyncPowerPacket(this));
    }

    public void copyFrom(PlayerPowerCapability other) {
        this.activePower = other.activePower;
        this.selectedAbilityIndex = other.selectedAbilityIndex;
        this.xpMap.clear();
        this.xpMap.putAll(other.xpMap);
        this.cooldownTicksRemaining = 0;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("ActivePower", activePower.name());
        tag.putInt("SelectedIndex", selectedAbilityIndex);
        tag.putInt("CooldownRemaining", cooldownTicksRemaining);
        tag.putInt("CooldownTotal", cooldownTotalTicks);
        CompoundTag xpTag = new CompoundTag();
        for (Map.Entry<PowerType, Integer> entry : xpMap.entrySet()) {
            xpTag.putInt(entry.getKey().name(), entry.getValue());
        }
        tag.put("XpMap", xpTag);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        try {
            this.activePower = PowerType.valueOf(nbt.getString("ActivePower"));
        } catch (Exception e) {
            this.activePower = PowerType.NONE;
        }
        this.selectedAbilityIndex = nbt.getInt("SelectedIndex");
        this.cooldownTicksRemaining = nbt.getInt("CooldownRemaining");
        this.cooldownTotalTicks = Math.max(1, nbt.getInt("CooldownTotal"));
        if (nbt.contains("XpMap")) {
            CompoundTag xpTag = nbt.getCompound("XpMap");
            for (PowerType p : PowerType.values()) {
                if (xpTag.contains(p.name())) {
                    xpMap.put(p, xpTag.getInt(p.name()));
                }
            }
        }
    }

    public static LazyOptional<PlayerPowerCapability> get(Player player) {
        return player.getCapability(CAPABILITY);
    }

    public static class Provider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
        private final PlayerPowerCapability backend = new PlayerPowerCapability();
        private final LazyOptional<PlayerPowerCapability> optional = LazyOptional.of(() -> backend);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return CAPABILITY.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return backend.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            backend.deserializeNBT(nbt);
        }
    }

    public static class Events {
        @SubscribeEvent
        public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                event.addCapability(ID, new Provider());
            }
        }

        @SubscribeEvent
        public static void onPlayerClone(PlayerEvent.Clone event) {
            event.getOriginal().reviveCaps();
            get(event.getOriginal()).ifPresent(oldCap ->
                get(event.getEntity()).ifPresent(newCap -> newCap.copyFrom(oldCap))
            );
            event.getOriginal().invalidateCaps();
        }

        @SubscribeEvent
        public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer sp) {
                get(sp).ifPresent(cap -> cap.syncToClient(sp));
            }
     @SubscribeEvent
        public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer sp) {
                get(sp).ifPresent(cap -> cap.syncToClient(sp));
            }
        }

        @SubscribeEvent
        public static void onPlayerTick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
            if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
            if (!event.player.level().isClientSide && event.player instanceof ServerPlayer sp) {
                get(sp).ifPresent(cap -> {
                    if (cap.getCooldownTicksRemaining() > 0) {
                        cap.tickCooldown();
                        if (cap.getCooldownTicksRemaining() == 0) {
                            cap.syncToClient(sp);
                        }
                    }
                });
            }
        }
    }
}   }
    }
}
