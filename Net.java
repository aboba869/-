package com.gtamod;

import com.gtamod.game.Characters;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public final class Net {
    public static final Identifier SYNC = GtaMod.id("sync");
    public static final Identifier ORGANS = GtaMod.id("organs");
    public static final Identifier ABILITY = GtaMod.id("ability");

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(ABILITY, (server, player, handler, buf, sender) ->
                server.execute(() -> Characters.useAbility(player)));
    }
}
