package com.gtamod.game;

import com.gtamod.data.Economy;
import com.gtamod.data.PlayerData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public final class Debt {
    private static final String[] LINES = {
            "Эй, %s! Ты должен %d $. Мы знаем, где ты живёшь!",
            "%s, время платить. Долг: %d $.",
            "Мы уже рядом, %s. Верни %d $ по-хорошему.",
            "%s, от нас не спрятаться! Долг %d $ растёт.",
            "Последнее предупреждение, %s: %d $. Или мы придём за тобой."
    };

    public static String tag(UUID id) {
        return "gtamod_col_" + id;
    }

    public static boolean isOverdue(PlayerData d, long now) {
        return d.debt > 0 && now >= d.dueTick;
    }

    /** Вызывается раз в 2 секунды. */
    public static void tick(ServerPlayerEntity p, int serverTicks) {
        PlayerData d = Economy.data(p);
        if (d.debt <= 0) return;
        ServerWorld w = p.getServerWorld();
        long now = w.getTime();

        if (now >= d.nextInterest) {
            long add = Math.max(1, d.debt / 10);
            d.debt += add;
            d.nextInterest = now + 24000;
            Economy.say(p, "Банк начислил проценты: +" + add + " $. Долг: " + d.debt + " $", Formatting.RED);
            Economy.sync(p);
        }

        if (!isOverdue(d, now)) return;

        if (serverTicks % 100 == 0) {
            Random r = p.getRandom();
            String line = String.format(LINES[r.nextInt(LINES.length)], p.getName().getString(), d.debt);
            p.sendMessage(Text.literal("<Коллектор> ").formatted(Formatting.DARK_RED)
                    .append(Text.literal(line).formatted(Formatting.RED)), false);

            int wanted = (int) Math.min(4, 1 + d.debt / 5000);
            int have = countCollectors(w, p);
            if (have < wanted) spawnCollector(p, w);
        }
    }

    private static List<VindicatorEntity> collectors(ServerWorld w, ServerPlayerEntity p) {
        String tag = tag(p.getUuid());
        return w.getEntitiesByType(EntityType.VINDICATOR, e -> e.getCommandTags().contains(tag));
    }

    private static int countCollectors(ServerWorld w, ServerPlayerEntity p) {
        return collectors(w, p).size();
    }

    private static void spawnCollector(ServerPlayerEntity p, ServerWorld w) {
        Random r = p.getRandom();
        double ang = r.nextDouble() * Math.PI * 2;
        double dist = 14 + r.nextInt(8);
        int x = (int) (p.getX() + Math.cos(ang) * dist);
        int z = (int) (p.getZ() + Math.sin(ang) * dist);
        int y = w.getRegistryKey() == World.OVERWORLD
                ? w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z)
                : p.getBlockY();
        VindicatorEntity v = EntityType.VINDICATOR.create(w);
        if (v == null) return;
        v.refreshPositionAndAngles(x + 0.5, y, z + 0.5, r.nextFloat() * 360f, 0f);
        v.setCustomName(Text.literal("Коллектор").formatted(Formatting.DARK_RED));
        v.setCustomNameVisible(true);
        v.addCommandTag(tag(p.getUuid()));
        v.setPersistent();
        v.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        v.setTarget(p);
        w.spawnEntity(v);
    }

    public static void removeCollectors(MinecraftServer server, UUID id) {
        String tag = tag(id);
        for (ServerWorld w : server.getWorlds()) {
            for (VindicatorEntity v : w.getEntitiesByType(EntityType.VINDICATOR, e -> e.getCommandTags().contains(tag))) {
                v.discard();
            }
        }
    }
}
