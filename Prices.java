package com.gtamod.data;

import com.gtamod.item.CarItem;
import com.gtamod.item.GunItem;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.HashMap;
import java.util.Map;

public final class Prices {
    private static final Map<Item, Long> TABLE = new HashMap<>();

    static {
        put(Items.NETHERITE_BLOCK, 27000);
        put(Items.NETHERITE_INGOT, 3000);
        put(Items.NETHERITE_SCRAP, 600);
        put(Items.ANCIENT_DEBRIS, 700);
        put(Items.DIAMOND_BLOCK, 3600);
        put(Items.DIAMOND, 400);
        put(Items.EMERALD_BLOCK, 2250);
        put(Items.EMERALD, 250);
        put(Items.GOLD_BLOCK, 540);
        put(Items.GOLD_INGOT, 60);
        put(Items.IRON_BLOCK, 225);
        put(Items.IRON_INGOT, 25);
        put(Items.COPPER_INGOT, 8);
        put(Items.COAL, 6);
        put(Items.LAPIS_LAZULI, 12);
        put(Items.REDSTONE, 5);
        put(Items.QUARTZ, 10);
        put(Items.WHEAT, 2);
        put(Items.BREAD, 6);
        put(Items.COOKED_BEEF, 12);
        put(Items.ROTTEN_FLESH, 1);
        put(Items.BONE, 3);
        put(Items.STRING, 3);
        put(Items.GUNPOWDER, 7);
        put(Items.SLIME_BALL, 8);
        put(Items.ENDER_PEARL, 40);
        put(Items.BLAZE_ROD, 35);
        put(Items.GHAST_TEAR, 120);
        put(Items.NAUTILUS_SHELL, 150);
        put(Items.HEART_OF_THE_SEA, 2000);
        put(Items.TRIDENT, 1500);
        put(Items.GOLDEN_APPLE, 200);
        put(Items.ENCHANTED_GOLDEN_APPLE, 2500);
        put(Items.TOTEM_OF_UNDYING, 1800);
        put(Items.ELYTRA, 3500);
        put(Items.NETHER_STAR, 6000);
        put(Items.BEACON, 8000);
        put(Items.DRAGON_EGG, 20000);
        put(Items.DIAMOND_SWORD, 500);
        put(Items.DIAMOND_PICKAXE, 700);
        put(Items.DIAMOND_AXE, 700);
        put(Items.DIAMOND_HELMET, 900);
        put(Items.DIAMOND_CHESTPLATE, 1400);
        put(Items.DIAMOND_LEGGINGS, 1200);
        put(Items.DIAMOND_BOOTS, 700);
    }

    private static void put(Item item, long price) {
        TABLE.put(item, price);
    }

    /** Цена за один предмет. */
    public static long unit(ItemStack s) {
        Item i = s.getItem();
        long base;
        Long v = TABLE.get(i);
        if (v != null) {
            base = v;
        } else if (i instanceof GunItem || i instanceof CarItem) {
            base = 1;
        } else {
            switch (s.getRarity()) {
                case UNCOMMON -> base = 15;
                case RARE -> base = 60;
                case EPIC -> base = 250;
                default -> base = 2;
            }
        }
        base += EnchantmentHelper.get(s).size() * 40L;
        return base;
    }

    /** Цена за весь стак. */
    public static long total(ItemStack s) {
        return unit(s) * s.getCount();
    }
}
