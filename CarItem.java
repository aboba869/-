package com.gtamod.item;

import com.gtamod.entity.CarEntity;
import com.gtamod.entity.ModEntities;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CarItem extends Item {
    private final int variant;

    public CarItem(Settings settings, int variant) {
        super(settings);
        this.variant = variant;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        World w = ctx.getWorld();
        if (!(w instanceof ServerWorld sw)) return ActionResult.SUCCESS;
        CarEntity car = ModEntities.CAR.create(sw);
        if (car == null) return ActionResult.FAIL;
        BlockPos pos = ctx.getBlockPos().offset(ctx.getSide());
        car.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, ctx.getPlayerYaw(), 0);
        car.setYaw(ctx.getPlayerYaw());
        car.setVariant(variant);
        sw.spawnEntity(car);
        if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative()) {
            ctx.getStack().decrement(1);
        }
        return ActionResult.CONSUME;
    }
}
