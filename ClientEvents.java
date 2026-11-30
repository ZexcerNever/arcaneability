package com.example.arcaneascension.client;

import com.example.arcaneascension.ArcaneAscensionMod;
import com.example.arcaneascension.capability.PlayerPowerCapability;
import com.example.arcaneascension.network.CastAbilityPacket;
import com.example.arcaneascension.network.CycleAbilityPacket;
import com.example.arcaneascension.network.ModNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {
    public static final String CATEGORY = "category.arcaneascension";

    public static final KeyMapping CAST_KEY = new KeyMapping(
            "key.arcaneascension.cast", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping NEXT_ABILITY_KEY = new KeyMapping(
            "key.arcaneascension.next_ability", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping PREV_ABILITY_KEY = new KeyMapping(
            "key.arcaneascension.prev_ability", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY);

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(CAST_KEY);
        event.register(NEXT_ABILITY_KEY);
        event.register(PREV_ABILITY_KEY);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        PlayerPowerCapability.get(mc.player).ifPresent(PlayerPowerCapability::tickCooldown);

        while (CAST_KEY.consumeClick()) {
            ModNetwork.sendToServer(new CastAbilityPacket());
        }
        while (NEXT_ABILITY_KEY.consumeClick()) {
            ModNetwork.sendToServer(new CycleAbilityPacket(1));
        }
        while (PREV_ABILITY_KEY.consumeClick()) {
            ModNetwork.sendToServer(new CycleAbilityPacket(-1));
        }
    }
}
