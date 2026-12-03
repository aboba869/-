package com.gtamod.data;

import com.gtamod.Net;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.UUID;

public final class Economy {
    public static PlayerData data(ServerPlayerEntity p) {
        MoneyState s = MoneyState.get(p.getServer());
        s.markDirty();
        return s.of(p.getUuid());
    }

    public static void add(ServerPlayerEntity p, long amount) {
        data(p).cash += amount;
        sync(p);
    }

    public static boolean take(ServerPlayerEntity p, long amount) {
        PlayerData d = data(p);
        if (d.cash < amount) return false;
        d.cash -= amount;
        sync(p);
        return true;
    }

    public static void say(ServerPlayerEntity p, String text, Formatting color) {
        p.sendMessage(Text.literal(text).formatted(color), false);
    }

    public static void sync(ServerPlayerEntity p) {
        PlayerData d = data(p);
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeLong(d.cash);
        buf.writeLong(d.debt);
        buf.writeInt(d.character);
        buf.writeLong(Math.max(0, d.abilityReady - p.getWorld().getTime()));
        ServerPlayNetworking.send(p, Net.SYNC, buf);
    }

    public static void sendOrgans(ServerPlayerEntity to, UUID who, int mask) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeUuid(who);
        buf.writeInt(mask);
        ServerPlayNetworking.send(to, Net.ORGANS, buf);
    }

    public static void broadcastOrgans(ServerPlayerEntity p) {
        int mask = data(p).organs;
        for (ServerPlayerEntity other : p.getServer().getPlayerManager().getPlayerList()) {
            sendOrgans(other, p.getUuid(), mask);
        }
    }

    public static void sendAllOrgansTo(ServerPlayerEntity joiner) {
        for (ServerPlayerEntity other : joiner.getServer().getPlayerManager().getPlayerList()) {
            sendOrgans(joiner, other.getUuid(), data(other).organs);
        }
    }
}
