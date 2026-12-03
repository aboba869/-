package com.gtamod.item;

import com.gtamod.data.Economy;
import com.gtamod.data.Prices;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Телефон: ПКМ продаёт предмет из другой руки. Присед + ПКМ — только узнать цену. */
public class PhoneItem extends Item {
    public PhoneItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack self = player.getStackInHand(hand);
        if (world.isClient || !(player instanceof ServerPlayerEntity sp)) {
            return TypedActionResult.success(self, world.isClient);
        }
        ItemStack other = player.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
        if (other.isEmpty() || other.getItem() instanceof PhoneItem) {
            Economy.say(sp, "Возьми в другую руку предмет, который хочешь продать. Присед + ПКМ — узнать цену.", Formatting.YELLOW);
            return TypedActionResult.success(self, false);
        }
        long total = Prices.total(other);
        if (player.isSneaking()) {
            Economy.say(sp, other.getName().getString() + ": " + Prices.unit(other) + " $ за штуку, весь стак — " + total + " $", Formatting.AQUA);
            return TypedActionResult.success(self, false);
        }
        String name = other.getName().getString();
        int count = other.getCount();
        other.setCount(0);
        Economy.add(sp, total);
        Economy.say(sp, "Продано: " + name + " x" + count + " за " + total + " $", Formatting.GREEN);
        return TypedActionResult.success(self, false);
    }
}
