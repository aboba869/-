package com.gtamod.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ClientState {
    public static long cash = 0;
    public static long debt = 0;
    public static int character = 1;
    public static long abilityReadyAt = 0;
    public static final Map<UUID, Integer> ORGANS = new HashMap<>();
}
