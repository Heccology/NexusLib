package net.hecco.nexuslib.lib.selectedItemNametagRegistry;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

public class NLSelectedItemNametagRegistry {
    private static final Map<Item, CustomItemNametag> REGISTRY = new LinkedHashMap<>();

    public static void register(ItemLike item, CustomItemNametag nametag) {
        REGISTRY.put(item.asItem(), nametag);
    }

    public static Map<Item, CustomItemNametag> getValues() {
        return REGISTRY;
    }

    public record CustomItemNametag(BiFunction<ItemStack, Component, List<Component>> components, BiFunction<ItemStack, Component, Boolean> persistent) {

    }
}
