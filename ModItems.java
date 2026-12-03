package com.gtamod.item;

import com.gtamod.block.ModBlocks;
import com.gtamod.GtaMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class ModItems {
    public static final Item PHONE = reg("phone", new PhoneItem(new Item.Settings().maxCount(1)));
    public static final Item AMMO = reg("ammo", new Item(new Item.Settings()));
    public static final Item ROCKET = reg("rocket", new Item(new Item.Settings()));

    public static final Item PISTOL = reg("pistol",
            new GunItem(new Item.Settings().maxCount(1), 6f, 8, 1, 0.01f, 60, false, () -> ModItems.AMMO));
    public static final Item SMG = reg("smg",
            new GunItem(new Item.Settings().maxCount(1), 3.5f, 2, 1, 0.04f, 50, false, () -> ModItems.AMMO));
    public static final Item SHOTGUN = reg("shotgun",
            new GunItem(new Item.Settings().maxCount(1), 3f, 25, 8, 0.12f, 25, false, () -> ModItems.AMMO));
    public static final Item SNIPER = reg("sniper",
            new GunItem(new Item.Settings().maxCount(1), 18f, 35, 1, 0f, 150, false, () -> ModItems.AMMO));
    public static final Item RPG = reg("rpg",
            new GunItem(new Item.Settings().maxCount(1), 0f, 60, 1, 0f, 80, true, () -> ModItems.ROCKET));

    public static final Item CAR_SEDAN = reg("car_sedan", new CarItem(new Item.Settings().maxCount(1), 0));
    public static final Item CAR_SPORT = reg("car_sport", new CarItem(new Item.Settings().maxCount(1), 1));
    public static final Item CAR_PICKUP = reg("car_pickup", new CarItem(new Item.Settings().maxCount(1), 2));
    public static final Item CAR_MUSCLE = reg("car_muscle", new CarItem(new Item.Settings().maxCount(1), 3));

    public static final Item[] CARS = {CAR_SEDAN, CAR_SPORT, CAR_PICKUP, CAR_MUSCLE};

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, GtaMod.id("main"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(PHONE))
                    .displayName(Text.translatable("itemGroup.gtamod.main"))
                    .entries((ctx, entries) -> {
                        entries.add(PHONE);
                        entries.add(ModBlocks.CASINO_ITEM);
                        entries.add(AMMO);
                        entries.add(ROCKET);
                        entries.add(PISTOL);
                        entries.add(SMG);
                        entries.add(SHOTGUN);
                        entries.add(SNIPER);
                        entries.add(RPG);
                        for (Item c : CARS) entries.add(c);
                    })
                    .build());

    private static Item reg(String name, Item item) {
        return Registry.register(Registries.ITEM, GtaMod.id(name), item);
    }

    public static void register() {
        // вызов нужен, чтобы класс загрузился и статические поля зарегистрировались
    }
}
