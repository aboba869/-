package com.gtamod.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MoneyState extends PersistentState {
    public final Map<UUID, PlayerData> players = new HashMap<>();

    public static MoneyState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager()
                .getOrCreate(MoneyState::fromNbt, MoneyState::new, "gtamod_data");
    }

    public PlayerData of(UUID id) {
        return players.computeIfAbsent(id, k -> new PlayerData());
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound all = new NbtCompound();
        players.forEach((k, v) -> all.put(k.toString(), v.toNbt()));
        nbt.put("players", all);
        return nbt;
    }

    public static MoneyState fromNbt(NbtCompound nbt) {
        MoneyState s = new MoneyState();
        NbtCompound all = nbt.getCompound("players");
        for (String key : all.getKeys()) {
            try {
                s.players.put(UUID.fromString(key), PlayerData.fromNbt(all.getCompound(key)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return s;
    }
}
