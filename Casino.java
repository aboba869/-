package com.gtamod.game;

import com.gtamod.data.Economy;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.random.Random;

import java.util.Set;

public final class Casino {
    private static final String[] SYM = {"Вишня", "Лимон", "Колокол", "Алмаз", "СЕМЁРКА"};
    private static final int[] MULT = {8, 10, 12, 20, 40};
    private static final Set<Integer> RED = Set.of(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36);

    private static boolean pay(ServerPlayerEntity p, long bet) {
        if (!Economy.take(p, bet)) {
            Economy.say(p, "Не хватает денег для ставки " + bet + " $", Formatting.RED);
            return false;
        }
        return true;
    }

    private static void win(ServerPlayerEntity p, long amount) {
        if (amount > 0) Economy.add(p, amount);
    }

    public static void slots(ServerPlayerEntity p, long bet) {
        if (!pay(p, bet)) return;
        Random r = p.getRandom();
        int a = r.nextInt(5), b = r.nextInt(5), c = r.nextInt(5);
        String line = "[ " + SYM[a] + " | " + SYM[b] + " | " + SYM[c] + " ]";
        long prize;
        if (a == b && b == c) {
            prize = bet * MULT[a];
            Economy.say(p, line + " ДЖЕКПОТ! +" + prize + " $", Formatting.GOLD);
        } else if (a == b || b == c || a == c) {
            prize = bet / 2;
            Economy.say(p, line + " Пара. Вернулась половина ставки: " + prize + " $", Formatting.YELLOW);
        } else {
            prize = 0;
            Economy.say(p, line + " Проигрыш −" + bet + " $", Formatting.RED);
        }
        win(p, prize);
    }

    public static void roulette(ServerPlayerEntity p, long bet, String pick) {
        String s = pick.toLowerCase();
        int number = -1;
        boolean valid = s.equals("red") || s.equals("black") || s.equals("zero");
        if (!valid) {
            try {
                number = Integer.parseInt(s);
                valid = number >= 0 && number <= 36;
            } catch (NumberFormatException ignored) {
            }
        }
        if (!valid) {
            Economy.say(p, "Ставка: red, black, zero или число 0-36", Formatting.RED);
            return;
        }
        if (!pay(p, bet)) return;
        int roll = p.getRandom().nextInt(37);
        String color = roll == 0 ? "зелёное" : RED.contains(roll) ? "красное" : "чёрное";
        long prize = 0;
        if (s.equals("red") && RED.contains(roll)) prize = bet * 2;
        else if (s.equals("black") && roll != 0 && !RED.contains(roll)) prize = bet * 2;
        else if (s.equals("zero") && roll == 0) prize = bet * 36;
        else if (number == roll) prize = bet * 36;
        if (prize > 0) {
            Economy.say(p, "Выпало " + roll + " (" + color + "). Выигрыш +" + prize + " $", Formatting.GOLD);
        } else {
            Economy.say(p, "Выпало " + roll + " (" + color + "). Проигрыш −" + bet + " $", Formatting.RED);
        }
        win(p, prize);
    }

    public static void coin(ServerPlayerEntity p, long bet, String side) {
        boolean heads = side.equalsIgnoreCase("heads");
        if (!heads && !side.equalsIgnoreCase("tails")) {
            Economy.say(p, "Выбери heads или tails", Formatting.RED);
            return;
        }
        if (!pay(p, bet)) return;
        boolean result = p.getRandom().nextInt(100) < 50;
        String name = result ? "орёл" : "решка";
        if (result == heads) {
            long prize = bet * 19 / 10;
            Economy.say(p, "Выпал " + name + ". Выигрыш +" + prize + " $", Formatting.GOLD);
            win(p, prize);
        } else {
            Economy.say(p, "Выпал " + name + ". Проигрыш −" + bet + " $", Formatting.RED);
        }
    }
}
