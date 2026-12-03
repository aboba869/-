package com.gtamod.game;

import com.gtamod.data.Economy;
import com.gtamod.data.PlayerData;
import com.gtamod.item.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class ServerEvents {
    private static void setup(ServerPlayerEntity p) {
        PlayerData d = Economy.data(p);
        if (!d.gotPhone || p.getInventory().count(ModItems.PHONE) == 0) {
            p.getInventory().offerOrDrop(new ItemStack(ModItems.PHONE));
            d.gotPhone = true;
        }
        OrganManager.applyAttributes(p);
        Economy.sync(p);
        Economy.broadcastOrgans(p);
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.player;
            setup(p);
            Economy.sendAllOrgansTo(p);
            Economy.say(p, "Добро пожаловать! /character — персонажи, /shop — магазин, /bank balance — банк, телефон — продажа вещей.",
                    Formatting.GOLD);
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            setup(newPlayer);
            Economy.sendAllOrgansTo(newPlayer);
        });

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killed) -> {
            if (!(entity instanceof ServerPlayerEntity p)) return;
            long reward = 0;
            if (killed instanceof VillagerEntity) {
                reward = 200 + p.getRandom().nextInt(300);
            } else if (killed instanceof WanderingTraderEntity) {
                reward = 300 + p.getRandom().nextInt(200);
            } else if (killed instanceof HostileEntity) {
                reward = 10 + p.getRandom().nextInt(20);
            } else if (killed instanceof AnimalEntity) {
                reward = 5;
            }
            if (reward > 0) {
                Economy.add(p, reward);
                p.sendMessage(Text.literal("+" + reward + " $").formatted(Formatting.GREEN), true);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int t = server.getTicks();
            if (t % 40 != 0) return;
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                Characters.applyPassive(p);
                OrganManager.tick(p);
                Debt.tick(p, t);
            }
        });
    }
}
