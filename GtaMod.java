package com.gtamod;

import com.gtamod.block.ModBlocks;
import com.gtamod.entity.ModEntities;
import com.gtamod.game.ModCommands;
import com.gtamod.game.ServerEvents;
import com.gtamod.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class GtaMod implements ModInitializer {
    public static final String ID = "gtamod";

    public static Identifier id(String path) {
        return new Identifier(ID, path);
    }

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModItems.register();
        ModEntities.register();
        Net.registerServer();
        ModCommands.register();
        ServerEvents.register();
    }
}
