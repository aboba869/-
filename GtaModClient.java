package com.gtamod.client;

import com.gtamod.Net;
import com.gtamod.entity.ModEntities;
import com.gtamod.game.Characters;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public class GtaModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CarModel.LAYER, CarModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.CAR, CarRenderer::new);

        KeyBinding abilityKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gtamod.ability", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.gtamod"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (abilityKey.wasPressed()) {
                ClientPlayNetworking.send(Net.ABILITY, PacketByteBufs.create());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(Net.SYNC, (client, handler, buf, sender) -> {
            long cash = buf.readLong();
            long debt = buf.readLong();
            int character = buf.readInt();
            long readyIn = buf.readLong();
            client.execute(() -> {
                ClientState.cash = cash;
                ClientState.debt = debt;
                ClientState.character = character;
                long now = client.world != null ? client.world.getTime() : 0;
                ClientState.abilityReadyAt = now + readyIn;
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(Net.ORGANS, (client, handler, buf, sender) -> {
            UUID who = buf.readUuid();
            int mask = buf.readInt();
            client.execute(() -> ClientState.ORGANS.put(who, mask));
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.ORGANS.clear());

        HudRenderCallback.EVENT.register((ctx, tickDelta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int y = 6;
            ctx.drawTextWithShadow(mc.textRenderer, "$ " + ClientState.cash, 6, y, 0x55FF55);
            y += 11;
            if (ClientState.debt > 0) {
                ctx.drawTextWithShadow(mc.textRenderer, "Долг: " + ClientState.debt + " $", 6, y, 0xFF5555);
                y += 11;
            }
            long left = mc.world == null ? 0 : Math.max(0, ClientState.abilityReadyAt - mc.world.getTime());
            String ability = left == 0 ? "готова [R]" : (left / 20 + 1) + " сек";
            ctx.drawTextWithShadow(mc.textRenderer,
                    Characters.name(ClientState.character) + " — способность: " + ability, 6, y, 0xFFFFFF);
        });
    }
}
