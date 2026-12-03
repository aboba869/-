package com.gtamod.game;

import com.gtamod.data.Economy;
import com.gtamod.data.Organ;
import com.gtamod.data.PlayerData;
import com.gtamod.item.ModItems;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class ModCommands {
    private record ShopItem(String id, String name, long price, Supplier<ItemStack> stack) {
    }

    private static final List<ShopItem> SHOP = new ArrayList<>();

    private static void initShop() {
        if (!SHOP.isEmpty()) return;
        SHOP.add(new ShopItem("pistol", "Пистолет", 1500, () -> new ItemStack(ModItems.PISTOL)));
        SHOP.add(new ShopItem("smg", "Пистолет-пулемёт", 4000, () -> new ItemStack(ModItems.SMG)));
        SHOP.add(new ShopItem("shotgun", "Дробовик", 3500, () -> new ItemStack(ModItems.SHOTGUN)));
        SHOP.add(new ShopItem("sniper", "Снайперская винтовка", 9000, () -> new ItemStack(ModItems.SNIPER)));
        SHOP.add(new ShopItem("rpg", "Гранатомёт", 20000, () -> new ItemStack(ModItems.RPG)));
        SHOP.add(new ShopItem("ammo", "Патроны x30", 500, () -> new ItemStack(ModItems.AMMO, 30)));
        SHOP.add(new ShopItem("rockets", "Ракеты x3", 1500, () -> new ItemStack(ModItems.ROCKET, 3)));
        SHOP.add(new ShopItem("car_sedan", "Седан «Метро»", 5000, () -> new ItemStack(ModItems.CAR_SEDAN)));
        SHOP.add(new ShopItem("car_sport", "Спорткар «Комета»", 15000, () -> new ItemStack(ModItems.CAR_SPORT)));
        SHOP.add(new ShopItem("car_pickup", "Пикап «Бизон»", 8000, () -> new ItemStack(ModItems.CAR_PICKUP)));
        SHOP.add(new ShopItem("car_muscle", "Маслкар «Громила»", 12000, () -> new ItemStack(ModItems.CAR_MUSCLE)));
    }

    private static ServerPlayerEntity player(com.mojang.brigadier.context.CommandContext<ServerCommandSource> c)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return c.getSource().getPlayerOrThrow();
    }

    public static void register() {
        initShop();
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
            registerBank(dispatcher);
            registerShop(dispatcher);
            registerCasino(dispatcher);
            registerOrgan(dispatcher);
            registerCharacter(dispatcher);
            dispatcher.register(literal("phone").executes(c -> {
                ServerPlayerEntity p = player(c);
                p.getInventory().offerOrDrop(new ItemStack(ModItems.PHONE));
                return 1;
            }));
        });
    }

    // ---------- БАНК ----------

    private static void registerBank(CommandDispatcher<ServerCommandSource> d) {
        d.register(literal("bank")
                .then(literal("balance").executes(c -> {
                    balance(player(c));
                    return 1;
                }))
                .then(literal("loan").then(argument("amount", LongArgumentType.longArg(100, 100000)).executes(c -> {
                    loan(player(c), LongArgumentType.getLong(c, "amount"), false);
                    return 1;
                })))
                .then(literal("micro").then(argument("amount", LongArgumentType.longArg(50, 3000)).executes(c -> {
                    loan(player(c), LongArgumentType.getLong(c, "amount"), true);
                    return 1;
                })))
                .then(literal("repay")
                        .then(literal("all").executes(c -> {
                            repay(player(c), Long.MAX_VALUE);
                            return 1;
                        }))
                        .then(argument("amount", LongArgumentType.longArg(1)).executes(c -> {
                            repay(player(c), LongArgumentType.getLong(c, "amount"));
                            return 1;
                        }))));
    }

    private static void balance(ServerPlayerEntity p) {
        PlayerData d = Economy.data(p);
        Economy.say(p, "Наличные: " + d.cash + " $", Formatting.GREEN);
        if (d.debt > 0) {
            long left = (d.dueTick - p.getWorld().getTime()) / 1200;
            String when = left > 0 ? "срок через ~" + left + " мин" : "ПРОСРОЧЕН";
            Economy.say(p, "Долг: " + d.debt + " $ (" + when + ")", Formatting.RED);
        } else {
            Economy.say(p, "Долгов нет.", Formatting.GRAY);
        }
        Economy.say(p, "Кредит: /bank loan <сумма> (комиссия 10%, до 100000). Микрозайм: /bank micro <сумма> (комиссия 40%, до 3000).", Formatting.GRAY);
    }

    private static void loan(ServerPlayerEntity p, long amount, boolean micro) {
        PlayerData d = Economy.data(p);
        long fee = micro ? amount * 40 / 100 : amount * 10 / 100;
        long limit = micro ? 20000 : 150000;
        if (d.debt + amount + fee > limit) {
            Economy.say(p, "Превышен лимит долга (" + limit + " $). Сначала погаси часть долга.", Formatting.RED);
            return;
        }
        long now = p.getWorld().getTime();
        long due = now + (micro ? 12000 : 36000);
        if (d.debt == 0) {
            d.dueTick = due;
            d.nextInterest = now + 24000;
        } else {
            d.dueTick = Math.min(d.dueTick, due);
        }
        d.debt += amount + fee;
        d.cash += amount;
        Economy.say(p, (micro ? "Микрозайм" : "Кредит") + " выдан: +" + amount + " $. Долг: " + d.debt
                + " $. Верни за " + (micro ? 10 : 30) + " минут, иначе придут коллекторы.", Formatting.YELLOW);
        Economy.sync(p);
    }

    private static void repay(ServerPlayerEntity p, long amount) {
        PlayerData d = Economy.data(p);
        if (d.debt <= 0) {
            Economy.say(p, "У тебя нет долгов.", Formatting.GRAY);
            return;
        }
        long pay = Math.min(Math.min(amount, d.debt), d.cash);
        if (pay <= 0) {
            Economy.say(p, "Нет наличных для погашения.", Formatting.RED);
            return;
        }
        d.cash -= pay;
        d.debt -= pay;
        if (d.debt == 0) {
            Debt.removeCollectors(p.getServer(), p.getUuid());
            Economy.say(p, "Долг полностью погашен! Коллекторы отстали.", Formatting.GREEN);
        } else {
            Economy.say(p, "Погашено " + pay + " $. Остаток долга: " + d.debt + " $", Formatting.YELLOW);
        }
        Economy.sync(p);
    }

    // ---------- МАГАЗИН ----------

    private static void registerShop(CommandDispatcher<ServerCommandSource> d) {
        SuggestionProvider<ServerCommandSource> ids = (ctx, b) ->
                CommandSource.suggestMatching(SHOP.stream().map(ShopItem::id), b);
        d.register(literal("shop")
                .executes(c -> {
                    ServerPlayerEntity p = player(c);
                    Economy.say(p, "Магазин (/shop buy <id>):", Formatting.GOLD);
                    for (ShopItem s : SHOP) {
                        Economy.say(p, " " + s.id() + " — " + s.name() + " — " + s.price() + " $", Formatting.YELLOW);
                    }
                    return 1;
                })
                .then(literal("buy").then(argument("id", StringArgumentType.word()).suggests(ids).executes(c -> {
                    ServerPlayerEntity p = player(c);
                    String id = StringArgumentType.getString(c, "id");
                    for (ShopItem s : SHOP) {
                        if (s.id().equals(id)) {
                            if (!Economy.take(p, s.price())) {
                                Economy.say(p, "Не хватает денег: нужно " + s.price() + " $", Formatting.RED);
                            } else {
                                p.getInventory().offerOrDrop(s.stack().get());
                                Economy.say(p, "Куплено: " + s.name(), Formatting.GREEN);
                            }
                            return 1;
                        }
                    }
                    Economy.say(p, "Нет такого товара. Список: /shop", Formatting.RED);
                    return 0;
                }))));
    }

    // ---------- КАЗИНО ----------

    private static void registerCasino(CommandDispatcher<ServerCommandSource> d) {
        d.register(literal("casino")
                .then(literal("slots").then(argument("bet", LongArgumentType.longArg(10)).executes(c -> {
                    Casino.slots(player(c), LongArgumentType.getLong(c, "bet"));
                    return 1;
                })))
                .then(literal("roulette").then(argument("bet", LongArgumentType.longArg(10))
                        .then(argument("pick", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(List.of("red", "black", "zero"), b))
                                .executes(c -> {
                                    Casino.roulette(player(c), LongArgumentType.getLong(c, "bet"),
                                            StringArgumentType.getString(c, "pick"));
                                    return 1;
                                }))))
                .then(literal("coin").then(argument("bet", LongArgumentType.longArg(10))
                        .then(argument("side", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(List.of("heads", "tails"), b))
                                .executes(c -> {
                                    Casino.coin(player(c), LongArgumentType.getLong(c, "bet"),
                                            StringArgumentType.getString(c, "side"));
                                    return 1;
                                })))));
    }

    // ---------- ОРГАНЫ ----------

    private static void registerOrgan(CommandDispatcher<ServerCommandSource> d) {
        SuggestionProvider<ServerCommandSource> keys = (ctx, b) ->
                CommandSource.suggestMatching(Arrays.stream(Organ.values()).map(o -> o.key), b);
        d.register(literal("organ")
                .then(literal("list").executes(c -> {
                    ServerPlayerEntity p = player(c);
                    PlayerData data = Economy.data(p);
                    for (Organ o : Organ.values()) {
                        boolean gone = OrganManager.has(data.organs, o);
                        Economy.say(p, o.key + " — " + o.title + ": " + (gone ? "ПРОДАН (пересадка " + o.price * 3 + " $)"
                                : "на месте (цена продажи " + o.price + " $)"), gone ? Formatting.RED : Formatting.GREEN);
                    }
                    return 1;
                }))
                .then(literal("sell").then(argument("organ", StringArgumentType.word()).suggests(keys).executes(c -> {
                    ServerPlayerEntity p = player(c);
                    Organ o = Organ.byKey(StringArgumentType.getString(c, "organ"));
                    if (o == null) {
                        Economy.say(p, "Неизвестный орган. Список: /organ list", Formatting.RED);
                        return 0;
                    }
                    OrganManager.sell(p, o);
                    return 1;
                })))
                .then(literal("buy").then(argument("organ", StringArgumentType.word()).suggests(keys).executes(c -> {
                    ServerPlayerEntity p = player(c);
                    Organ o = Organ.byKey(StringArgumentType.getString(c, "organ"));
                    if (o == null) {
                        Economy.say(p, "Неизвестный орган. Список: /organ list", Formatting.RED);
                        return 0;
                    }
                    OrganManager.buyBack(p, o);
                    return 1;
                }))));
    }

    // ---------- ПЕРСОНАЖИ ----------

    private static void registerCharacter(CommandDispatcher<ServerCommandSource> d) {
        d.register(literal("character")
                .executes(c -> {
                    ServerPlayerEntity p = player(c);
                    int cur = Economy.data(p).character;
                    Economy.say(p, "Сейчас: " + Characters.describe(cur), Formatting.AQUA);
                    Economy.say(p, "Сменить: /character 1, 2 или 3. Способность — клавиша R.", Formatting.GRAY);
                    return 1;
                })
                .then(argument("n", IntegerArgumentType.integer(1, 3)).executes(c -> {
                    ServerPlayerEntity p = player(c);
                    int n = IntegerArgumentType.getInteger(c, "n");
                    Economy.data(p).character = n;
                    OrganManager.applyAttributes(p);
                    Economy.sync(p);
                    Economy.say(p, Characters.describe(n), Formatting.AQUA);
                    return 1;
                })));
    }
}
