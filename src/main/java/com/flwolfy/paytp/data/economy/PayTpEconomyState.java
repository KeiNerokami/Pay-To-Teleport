package com.flwolfy.paytp.data.economy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Persists free-credit balances and in-game cooldown progress per player. */
public final class PayTpEconomyState extends SavedData {

  private static final String PERSISTENT_STATE_ID = "paytp_economy_state";
  private static final Codec<CreditData> CREDIT_CODEC = RecordCodecBuilder.create(instance ->
      instance.group(
          Codec.INT.fieldOf("credits").forGetter(CreditData::credits),
          Codec.LONG.fieldOf("progressTicks").forGetter(CreditData::progressTicks)
      ).apply(instance, CreditData::new)
  );
  private static final Codec<PayTpEconomyState> ECONOMY_CODEC = RecordCodecBuilder.create(instance ->
      instance.group(
          Codec.unboundedMap(Codec.STRING, CREDIT_CODEC)
              .fieldOf("players")
              .forGetter(state -> state.players.entrySet().stream().collect(
                  Collectors.toMap(entry -> entry.getKey().toString(), Map.Entry::getValue)
              ))
      ).apply(instance, PayTpEconomyState::new)
  );

  public static final SavedDataType<PayTpEconomyState> TYPE = new SavedDataType<>(
      Identifier.withDefaultNamespace(PERSISTENT_STATE_ID),
      PayTpEconomyState::new,
      ECONOMY_CODEC,
      DataFixTypes.PLAYER
  );

  private final Map<UUID, CreditData> players;

  public PayTpEconomyState() {
    players = new HashMap<>();
  }

  private PayTpEconomyState(Map<String, CreditData> savedPlayers) {
    players = new HashMap<>();
    savedPlayers.forEach((uuid, data) -> players.put(UUID.fromString(uuid), data));
  }

  public int credits(UUID player) {
    return data(player, 0).credits();
  }

  public long progressTicks(UUID player) {
    return data(player, 0).progressTicks();
  }

  public void tick(UUID player, long intervalTicks, int minCredits, int maxCredits) {
    if (intervalTicks <= 0 || maxCredits <= 0) return;
    CreditData current = data(player, minCredits);
    long progress = current.progressTicks() + 1;
    int credits = Math.max(current.credits(), minCredits);
    while (progress >= intervalTicks && credits < maxCredits) {
      progress -= intervalTicks;
      credits++;
    }
    if (credits >= maxCredits) progress = 0;
    update(player, new CreditData(credits, progress));
  }

  public boolean consumeCredits(UUID player, int amount, int minCredits) {
    if (amount <= 0) return true;
    CreditData current = data(player, minCredits);
    if (current.credits() - amount < minCredits) return false;
    update(player, new CreditData(current.credits() - amount, current.progressTicks()));
    return true;
  }

  public int consumeAvailableCredits(UUID player, int amount, int minCredits) {
    if (amount <= 0) return 0;
    CreditData current = data(player, minCredits);
    int used = Math.min(Math.max(0, current.credits() - minCredits), amount);
    if (used > 0) {
      update(player, new CreditData(current.credits() - used, current.progressTicks()));
    }
    return used;
  }

  public void reduceCooldown(UUID player, long reductionTicks, long intervalTicks, int maxCredits) {
    if (reductionTicks <= 0 || intervalTicks <= 0 || maxCredits <= 0) return;
    CreditData current = data(player, 0);
    long progress = Math.max(0, current.progressTicks() - reductionTicks);
    int credits = current.credits();
    while (progress >= intervalTicks && credits < maxCredits) {
      progress -= intervalTicks;
      credits++;
    }
    if (credits >= maxCredits) progress = 0;
    update(player, new CreditData(credits, progress));
  }

  private CreditData data(UUID player, int minCredits) {
    return players.getOrDefault(player, new CreditData(minCredits, 0));
  }

  private void update(UUID player, CreditData data) {
    players.put(player, data);
    setDirty();
  }

  private record CreditData(int credits, long progressTicks) {}
}
