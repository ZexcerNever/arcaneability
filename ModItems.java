package com.example.arcaneascension.registry;

import com.example.arcaneascension.ArcaneAscensionMod;
import com.example.arcaneascension.item.PowerPotionItem;
import com.example.arcaneascension.power.PowerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ArcaneAscensionMod.MOD_ID);

    public static final RegistryObject<Item> POTION_TELEKINESIS = ITEMS.register("potion_telekinesis",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.TELEKINESIS, false));
    public static final RegistryObject<Item> POTION_PARKOUR = ITEMS.register("potion_parkour",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.PARKOUR, false));
    public static final RegistryObject<Item> POTION_MOB_FREEZE = ITEMS.register("potion_mob_freeze",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.MOB_FREEZE, false));
    public static final RegistryObject<Item> POTION_PORTALS = ITEMS.register("potion_portals",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.PORTALS, false));
    public static final RegistryObject<Item> POTION_NECROMANCY = ITEMS.register("potion_necromancy",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.NECROMANCY, false));
    public static final RegistryObject<Item> POTION_LIGHTNING = ITEMS.register("potion_lightning",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.LIGHTNING, false));
    public static final RegistryObject<Item> POTION_SUMMON_WEAPON = ITEMS.register("potion_summon_weapon",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.SUMMON_WEAPON, false));
    public static final RegistryObject<Item> POTION_TIME_SLOW = ITEMS.register("potion_time_slow",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.TIME_SLOW, false));

    // Special purification potion to reset abilities and test all 8 in one world
    public static final RegistryObject<Item> POTION_PURIFICATION = ITEMS.register("potion_purification",
            () -> new PowerPotionItem(new Item.Properties().stacksTo(16), PowerType.NONE, true));

    // Summoned weapons
    public static final RegistryObject<Item> ASTRAL_BLADE = ITEMS.register("astral_blade",
            () -> new SwordItem(Tiers.NETHERITE, 7, -2.2f, new Item.Properties()));
    public static final RegistryObject<Item> STORM_HALBERD = ITEMS.register("storm_halberd",
            () -> new SwordItem(Tiers.NETHERITE, 9, -2.6f, new Item.Properties()));
    public static final RegistryObject<Item> VOID_SCYTHE = ITEMS.register("void_scythe",
            () -> new SwordItem(Tiers.NETHERITE, 8, -2.4f, new Item.Properties()));
}
