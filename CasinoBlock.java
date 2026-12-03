package com.gtamod.block;

import com.gtamod.game.Casino;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Игровой автомат: ПКМ — ставка 100 $, с приседом — 1000 $. */
public class CasinoBlock extends Block {
    public CasinoBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            Casino.slots(sp, player.isSneaking() ? 1000 : 100);
        }
        return ActionResult.SUCCESS;
    }
}
