package com.springcell.avengersdoomsday.entity;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MarvelDoomsday.MOD_ID);
    public static final ResourceKey<EquipmentAsset> SPIDER_MAN_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            Identifier.fromNamespaceAndPath(MarvelDoomsday.MOD_ID, "spiderman")
    );

    public static final ArmorMaterial SPIDER_MAN_MATERIAL = new ArmorMaterial(
            25,
            Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6,
                    ArmorType.LEGGINGS, 5, ArmorType.BOOTS, 2),
            15,
            SoundEvents.ARMOR_EQUIP_GENERIC,
            1.0F,
            0.0F,
            ItemTags.REPAIRS_DIAMOND_ARMOR,
            SPIDER_MAN_ASSET
    );

    public static final DeferredItem<Item> SPIDERMAN_HELMET = ITEMS.registerItem(
            "spiderman_helmet", p -> new Item(p.humanoidArmor(SPIDER_MAN_MATERIAL, ArmorType.HELMET)));
    public static final DeferredItem<Item> SPIDERMAN_CHESTPLATE = ITEMS.registerItem(
            "spiderman_chestplate", p -> new Item(p.humanoidArmor(SPIDER_MAN_MATERIAL, ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> SPIDERMAN_LEGGINGS = ITEMS.registerItem(
            "spiderman_leggings", p -> new Item(p.humanoidArmor(SPIDER_MAN_MATERIAL, ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> SPIDERMAN_BOOTS = ITEMS.registerItem(
            "spiderman_boots", p -> new Item(p.humanoidArmor(SPIDER_MAN_MATERIAL, ArmorType.BOOTS)));

    private ModItems() {}
    public static void register(IEventBus bus) { ITEMS.register(bus); }
}
