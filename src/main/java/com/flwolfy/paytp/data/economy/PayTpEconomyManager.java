package com.flwolfy.paytp.data.economy;

import com.flwolfy.paytp.data.config.PayTpConfigData;
import com.flwolfy.paytp.util.PayTpCalculator;
import com.flwolfy.paytp.util.PayTpItemHandler;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import java.util.List;

/** Applies command costs, online-time credit recovery, and cooldown sacrifices. */
public final class PayTpEconomyManager {

  private static final long TICKS_PER_HOUR = 72_000L;
  private static PayTpEconomyManager instance;

  private PayTpEconomyManager() {}

  public static PayTpEconomyManager getInstance() {
    if (instance == null) instance = new PayTpEconomyManager();
    return instance;
  }

  private PayTpEconomyState state(MinecraftServer server) {
    ServerLevel overworld = server.overworld();
    return overworld.getDataStorage().computeIfAbsent(PayTpEconomyState.TYPE);
  }

  public void tick(MinecraftServer server, PayTpConfigData.Economy config) {
    long interval = config.creditIntervalHours() * TICKS_PER_HOUR;
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      state(server).tick(
          player.getUUID(), interval, config.minCredits(), config.maxCredits()
      );
    }
  }

  /** Describes a cost that has been checked but not deducted yet. */
  public record PaymentPlan(
      ServerPlayer player,
      int freeCredits,
      int itemCost
  ) {}

  /** Checks free credits and inventory/Ender Chest currency without changing state. */
  public PaymentPlan prepare(ServerPlayer player, int amount, PayTpConfigData config) {
    if (amount <= 0) return new PaymentPlan(player, 0, 0);
    PayTpEconomyState state = state(player.level().getServer());
    int credits = Math.max(
        state.credits(player.getUUID()), config.economy().minCredits()
    );
    int spendableCredits = Math.max(0, credits - config.economy().minCredits());
    int freeCredits = Math.min(amount, spendableCredits);
    int itemCost = amount - freeCredits;
    int itemBalance = PayTpCalculator.checkBalance(
        config.price().currencyItem(), player, config.deductionFlags()
    );
    if (itemBalance < itemCost) return null;
    return new PaymentPlan(player, freeCredits, itemCost);
  }

  /** Deducts a previously prepared cost after the command succeeds. */
  public boolean commit(PaymentPlan plan, PayTpConfigData config) {
    if (plan == null) return false;
    if (plan.itemCost() > 0 && !PayTpCalculator.proceedPayment(
        config.price().currencyItem(),
        plan.player(),
        plan.itemCost(),
        config.deductionFlags()
    )) return false;
    state(plan.player().level().getServer()).consumeAvailableCredits(
        plan.player().getUUID(), plan.freeCredits(), config.economy().minCredits()
    );
    return true;
  }

  public List<String> sacrificeSuggestions(PayTpConfigData.Economy config) {
    return config.sacrifices().stream()
        .map(PayTpConfigData.Economy.Sacrifice::suggestion)
        .toList();
  }

  /** Consumes one matching hotbar item and reduces the player's cooldown. */
  public boolean sacrifice(
      ServerPlayer player,
      String suggestion,
      PayTpConfigData.Economy config
  ) {
    PayTpConfigData.Economy.Sacrifice sacrifice = config.sacrifices().stream()
        .filter(candidate -> candidate.suggestion().equals(suggestion))
        .findFirst()
        .orElse(null);
    if (sacrifice == null) return false;

    Item item = PayTpItemHandler.getItemByStringId(sacrifice.item());
    if (!PayTpItemHandler.removeHotbarItem(player.getInventory(), item, 1)) return false;

    state(player.level().getServer()).reduceCooldown(
        player.getUUID(),
        sacrifice.cooldownReductionHours() * TICKS_PER_HOUR,
        config.creditIntervalHours() * TICKS_PER_HOUR,
        config.maxCredits()
    );
    return true;
  }

  public int credits(ServerPlayer player) {
    return state(player.level().getServer()).credits(player.getUUID());
  }
}
