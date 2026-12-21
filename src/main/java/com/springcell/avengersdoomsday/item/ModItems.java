package com.springcell.avengersdoomsday.item;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MarvelDoomsday.MOD_ID);

    public static final DeferredItem<Item> CAPTAIN_AMERICA_SHIELD =
            ITEMS.registerSimpleItem("captain_america_shield", new Item.Properties().stacksTo(1));

    private ModItems() {}
}