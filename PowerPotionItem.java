package com.example.arcaneascension.item;

import com.example.arcaneascension.capability.PlayerPowerCapability;
import com.example.arcaneascension.power.PowerType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.Level;

public class PowerPotionItem extends PotionItem {
    private final PowerType grantedPower;
    private final boolean isPurification;

    public PowerPotionItem(Properties properties, PowerType grantedPower, boolean isPurification) {
        super(properties);
        this.grantedPower = grantedPower;
        this.isPurification = isPurification;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            PlayerPowerCapability.get(player).ifPresent(cap -> {
                if (isPurification) {
                    cap.setActivePower(PowerType.NONE);
                    player.displayClientMessage(Component.literal("§dВсе способности очищены! Вы можете выпить новое зелье."), false);
                    level.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0f, 1.2f);
                } else {
                    cap.setActivePower(grantedPower);
                    int lvl = cap.getLevel(grantedPower);
                    player.displayClientMessage(Component.literal("§aПолучена сила: §l" + grantedPower.displayName + " §r§7(Уровень " + lvl + ")"), false);
                    level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
                }
                cap.syncToClient(player);
            });
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
public PowerType getGrantedPower() {
        return grantedPower;
    }
