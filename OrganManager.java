package com.gtamod.game;

import com.gtamod.data.Economy;
import com.gtamod.data.Organ;
import com.gtamod.data.PlayerData;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;

import java.util.UUID;

public final class OrganManager {
    private static final UUID HP_ORGAN = UUID.fromString("7a1c0f10-2b4e-4d5e-9a11-000000000001");
    private static final UUID HP_CHAR = UUID.fromString("7a1c0f10-2b4e-4d5e-9a11-000000000002");

    public static boolean has(int mask, Organ o) {
        return (mask & o.bit()) != 0;
    }

    public static void sell(ServerPlayerEntity p, Organ o) {
        PlayerData d = Economy.data(p);
        if (has(d.organs, o)) {
            Economy.say(p, "У тебя уже нет органа: " + o.title, Formatting.RED);
            return;
        }
        d.organs |= o.bit();
        d.cash += o.price;
        Economy.say(p, "Ты продал орган (" + o.title + ") за " + o.price + " $. Тебе плохо...", Formatting.DARK_RED);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 400, 0));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 600, 1));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 2));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
        refresh(p);
    }

    public static void buyBack(ServerPlayerEntity p, Organ o) {
        PlayerData d = Economy.data(p);
        if (!has(d.organs, o)) {
            Economy.say(p, "Этот орган у тебя на месте: " + o.title, Formatting.YELLOW);
            return;
        }
        long cost = o.price * 3;
        if (d.cash < cost) {
            Economy.say(p, "Пересадка стоит " + cost + " $, не хватает денег.", Formatting.RED);
            return;
        }
        d.cash -= cost;
        d.organs &= ~o.bit();
        Economy.say(p, "Пересадка прошла успешно: " + o.title + " (−" + cost + " $)", Formatting.GREEN);
        refresh(p);
    }

    public static void refresh(ServerPlayerEntity p) {
        applyAttributes(p);
        Economy.sync(p);
        Economy.broadcastOrgans(p);
    }

    public static void applyAttributes(ServerPlayerEntity p) {
        PlayerData d = Economy.data(p);
        EntityAttributeInstance hp = p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (hp == null) return;
        hp.removeModifier(HP_ORGAN);
        hp.removeModifier(HP_CHAR);
        double loss = 0;
        if (has(d.organs, Organ.LEFT_KIDNEY)) loss += 4;
        if (has(d.organs, Organ.RIGHT_KIDNEY)) loss += 4;
        if (has(d.organs, Organ.LIVER)) loss += 6;
        if (loss > 0) {
            hp.addPersistentModifier(new EntityAttributeModifier(HP_ORGAN, "gtamod_organ_hp", -loss,
                    EntityAttributeModifier.Operation.ADDITION));
        }
        if (d.character == 3) {
            hp.addPersistentModifier(new EntityAttributeModifier(HP_CHAR, "gtamod_char_hp", 4,
                    EntityAttributeModifier.Operation.ADDITION));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static StatusEffectInstance eff(StatusEffect e, int ticks, int amp) {
        return new StatusEffectInstance(e, ticks, amp, true, false, true);
    }

    /** Постоянные последствия, вызывается раз в 2 секунды. */
    public static void tick(ServerPlayerEntity p) {
        int m = Economy.data(p).organs;
        if (m == 0) return;
        int arms = (has(m, Organ.LEFT_ARM) ? 1 : 0) + (has(m, Organ.RIGHT_ARM) ? 1 : 0);
        int legs = (has(m, Organ.LEFT_LEG) ? 1 : 0) + (has(m, Organ.RIGHT_LEG) ? 1 : 0);
        int eyes = (has(m, Organ.LEFT_EYE) ? 1 : 0) + (has(m, Organ.RIGHT_EYE) ? 1 : 0);

        if (arms == 1) {
            p.addStatusEffect(eff(StatusEffects.MINING_FATIGUE, 100, 0));
        } else if (arms == 2) {
            p.addStatusEffect(eff(StatusEffects.MINING_FATIGUE, 100, 1));
            p.addStatusEffect(eff(StatusEffects.WEAKNESS, 100, 0));
        }
        if (legs == 1) {
            p.addStatusEffect(eff(StatusEffects.SLOWNESS, 100, 0));
        } else if (legs == 2) {
            p.addStatusEffect(eff(StatusEffects.SLOWNESS, 100, 2));
        }
        if (eyes == 1 && p.getRandom().nextInt(4) == 0) {
            p.addStatusEffect(eff(StatusEffects.DARKNESS, 60, 0));
        } else if (eyes == 2) {
            p.addStatusEffect(eff(StatusEffects.DARKNESS, 100, 0));
        }
        if (has(m, Organ.LIVER)) {
            p.addStatusEffect(eff(StatusEffects.HUNGER, 100, 0));
        }
    }
}
