package com.gtamod.game;

import com.gtamod.data.Economy;
import com.gtamod.data.PlayerData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;

public final class Characters {
    public static String name(int c) {
        return switch (c) {
            case 2 -> "Данни";
            case 3 -> "Рекс";
            default -> "Мик";
        };
    }

    public static String describe(int c) {
        return switch (c) {
            case 2 -> "Данни (Водитель): пассив — огнестойкость и прыгучесть. Способность «Нитро» — машины едут быстрее 8 сек (КД 45 сек).";
            case 3 -> "Рекс (Громила): пассив — +2 сердца. Способность «Ярость» — сила, защита и регенерация 10 сек (КД 60 сек).";
            default -> "Мик (Стрелок): пассив — скорость I. Способность «Замедление времени» — враги рядом замедляются, ты быстрее 10 сек (КД 60 сек).";
        };
    }

    private static StatusEffectInstance eff(net.minecraft.entity.effect.StatusEffect e, int ticks, int amp) {
        return new StatusEffectInstance(e, ticks, amp, true, false, true);
    }

    public static void applyPassive(ServerPlayerEntity p) {
        PlayerData d = Economy.data(p);
        switch (d.character) {
            case 2 -> {
                p.addStatusEffect(eff(StatusEffects.FIRE_RESISTANCE, 100, 0));
                p.addStatusEffect(eff(StatusEffects.JUMP_BOOST, 100, 0));
            }
            case 3 -> {
                // бонус здоровья выдаётся атрибутом в OrganManager.applyAttributes
            }
            default -> p.addStatusEffect(eff(StatusEffects.SPEED, 100, 0));
        }
    }

    public static void useAbility(ServerPlayerEntity p) {
        PlayerData d = Economy.data(p);
        long now = p.getWorld().getTime();
        if (now < d.abilityReady) {
            long sec = (d.abilityReady - now) / 20 + 1;
            Economy.say(p, "Способность перезаряжается: " + sec + " сек.", Formatting.RED);
            return;
        }
        long cooldown;
        switch (d.character) {
            case 2 -> {
                p.addStatusEffect(eff(StatusEffects.SPEED, 160, 3));
                cooldown = 45 * 20;
                Economy.say(p, "Нитро!", Formatting.AQUA);
            }
            case 3 -> {
                p.addStatusEffect(eff(StatusEffects.STRENGTH, 200, 2));
                p.addStatusEffect(eff(StatusEffects.RESISTANCE, 200, 1));
                p.addStatusEffect(eff(StatusEffects.REGENERATION, 200, 1));
                cooldown = 60 * 20;
                Economy.say(p, "Ярость!", Formatting.DARK_RED);
            }
            default -> {
                p.addStatusEffect(eff(StatusEffects.SPEED, 200, 2));
                p.addStatusEffect(eff(StatusEffects.HASTE, 200, 1));
                for (LivingEntity e : p.getWorld().getEntitiesByClass(LivingEntity.class,
                        p.getBoundingBox().expand(15), x -> x != p && !(x instanceof PlayerEntity))) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 3));
                }
                cooldown = 60 * 20;
                Economy.say(p, "Время замедляется...", Formatting.LIGHT_PURPLE);
            }
        }
        d.abilityReady = now + cooldown;
        Economy.sync(p);
    }
}
