package com.gtamod.data;

import net.minecraft.nbt.NbtCompound;

public class PlayerData {
    public long cash = 500;
    public long debt = 0;
    public long dueTick = 0;
    public long nextInterest = 0;
    public int organs = 0;
    public int character = 1;
    public boolean gotPhone = false;
    public long abilityReady = 0;

    public NbtCompound toNbt() {
        NbtCompound n = new NbtCompound();
        n.putLong("cash", cash);
        n.putLong("debt", debt);
        n.putLong("dueTick", dueTick);
        n.putLong("nextInterest", nextInterest);
        n.putInt("organs", organs);
        n.putInt("character", character);
        n.putBoolean("gotPhone", gotPhone);
        n.putLong("abilityReady", abilityReady);
        return n;
    }

    public static PlayerData fromNbt(NbtCompound n) {
        PlayerData d = new PlayerData();
        d.cash = n.getLong("cash");
        d.debt = n.getLong("debt");
        d.dueTick = n.getLong("dueTick");
        d.nextInterest = n.getLong("nextInterest");
        d.organs = n.getInt("organs");
        d.character = Math.max(1, Math.min(3, n.getInt("character")));
        d.gotPhone = n.getBoolean("gotPhone");
        d.abilityReady = n.getLong("abilityReady");
        return d;
    }
}
