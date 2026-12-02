package com.zanpro.survivaldebugstick;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public final class ModItems {
    public static final Item DEBUG_STICK = register(
            "debug_stick",
            SurvivalDebugStickItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .component(ModComponents.SELECTED_PROPERTY_INDEX, 0)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
    );

    private ModItems() {
    }

    public static void initialize() {
    }

    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties settings) {
        ResourceKey<Item> itemKey = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(SurvivalDebugStickMod.MOD_ID, name)
        );

        T item = factory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }
}