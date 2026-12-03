package com.gtamod.block;

import com.gtamod.GtaMod;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public final class ModBlocks {
    public static final Block CASINO = Registry.register(Registries.BLOCK, GtaMod.id("casino_machine"),
            new CasinoBlock(FabricBlockSettings.create().strength(3.0f).sounds(BlockSoundGroup.METAL)));
    public static final Item CASINO_ITEM = Registry.register(Registries.ITEM, GtaMod.id("casino_machine"),
            new BlockItem(CASINO, new Item.Settings()));

    public static void register() {
        // загрузка класса
    }
}
