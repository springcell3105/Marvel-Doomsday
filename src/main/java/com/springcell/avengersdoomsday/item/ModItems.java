package com.springcell.avengersdoomsday.item;

import com.springcell.avengersdoomsday.MarvelDoomsday;
import net.minecraft.world.item.ShieldItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MarvelDoomsday.MOD_ID);

    public static final DeferredItem<ShieldItem> CAPTAIN_AMERICA_SHIELD =
            ITEMS.register("captain_america_shield",
                    () -> new ShieldItem(new ShieldItem.Properties().durability(672)));

    private ModItems() {}
}