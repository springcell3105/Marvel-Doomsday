package com.springcell.avengersdoomsday.entity;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MarvelDoomsday.MOD_ID);

    private static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID,
                Identifier.fromNamespaceAndPath(MarvelDoomsday.MOD_ID, name));
    }

    private static ArmorMaterial material(ResourceKey<EquipmentAsset> asset) {
        return new ArmorMaterial(25,
                Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6,
                        ArmorType.LEGGINGS, 5, ArmorType.BOOTS, 2),
                15, SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 0.0F,
                ItemTags.REPAIRS_DIAMOND_ARMOR, asset);
    }

    public static final ArmorMaterial SPIDER_HELMET_MATERIAL = material(asset("spiderman_helmet"));
    public static final ArmorMaterial SPIDER_CHEST_MATERIAL = material(asset("spiderman_chestplate"));
    public static final ArmorMaterial SPIDER_LEGS_MATERIAL = material(asset("spiderman_leggings"));
    public static final ArmorMaterial SPIDER_BOOTS_MATERIAL = material(asset("spiderman_boots"));

    public static final DeferredItem<Item> SPIDERMAN_HELMET = ITEMS.registerItem(
            "spiderman_helmet", p -> new Item(p.humanoidArmor(SPIDER_HELMET_MATERIAL, ArmorType.HELMET)));
    public static final DeferredItem<Item> SPIDERMAN_CHESTPLATE = ITEMS.registerItem(
            "spiderman_chestplate", p -> new Item(p.humanoidArmor(SPIDER_CHEST_MATERIAL, ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> SPIDERMAN_LEGGINGS = ITEMS.registerItem(
            "spiderman_leggings", p -> new Item(p.humanoidArmor(SPIDER_LEGS_MATERIAL, ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> SPIDERMAN_BOOTS = ITEMS.registerItem(
            "spiderman_boots", p -> new Item(p.humanoidArmor(SPIDER_BOOTS_MATERIAL, ArmorType.BOOTS)));

    public static final DeferredItem<Item> MJOLNIR = ITEMS.registerItem("mjolnir", Item::new);
    public static final DeferredItem<Item> STORMBREAKER = ITEMS.registerItem("stormbreaker", Item::new);

    private ModItems() {}
    public static void register(IEventBus bus) { ITEMS.register(bus); }
}
