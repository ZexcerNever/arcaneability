package com.example.arcaneascension.client;

import com.example.arcaneascension.item.PowerPotionItem;
import com.example.arcaneascension.power.PowerType;
import com.example.arcaneascension.registry.ModItems;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.registries.RegistryObject;

public class ModItemColors {
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        for (RegistryObject<?> entry : ModItems.ITEMS.getEntries()) {
            if (entry.get() instanceof PowerPotionItem potion) {
                event.register((stack, tintIndex) -> {
                    if (tintIndex != 0) return 0xFFFFFF;
                    return potion.getGrantedPower() == PowerType.NONE
                            ? 0xF8FAFC
                            : potion.getGrantedPower().colorHex;
                }, potion);
            }
        }
    }
}
