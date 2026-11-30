package com.example.arcaneascension;

import com.example.arcaneascension.capability.PlayerPowerCapability;
import com.example.arcaneascension.client.ClientEvents;
import com.example.arcaneascension.client.PowerHudOverlay;
import com.example.arcaneascension.client.VfxRenderer;
import com.example.arcaneascension.network.ModNetwork;
import com.example.arcaneascension.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ArcaneAscensionMod.MOD_ID)
public class ArcaneAscensionMod {
    public static final String MOD_ID = "arcaneascension";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ArcaneAscensionMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(PlayerPowerCapability::register);
        modEventBus.addListener(ModNetwork::init);

        MinecraftForge.EVENT_BUS.register(PlayerPowerCapability.Events.class);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modEventBus.addListener(ClientEvents::registerKeys);
            modEventBus.addListener(PowerHudOverlay::registerOverlays);
            MinecraftForge.EVENT_BUS.register(ClientEvents.class);
            MinecraftForge.EVENT_BUS.register(VfxRenderer.class);
        });
    }
}
