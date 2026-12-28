package com.flwolfy.paytp.command.home;

import com.flwolfy.paytp.data.PayTpData;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class PayTpHomeState extends SavedData {

  private static final String PERSISTENT_STATE_ID = "paytp_home_state";
  private static final Codec<PayTpHomeState> HOME_CODEC = RecordCodecBuilder.create(instance ->
      instance.group(
          Codec.unboundedMap(
              Codec.STRING,   // UUID as string
              PayTpData.CODEC
          ).optionalFieldOf("homes", Map.of()).forGetter(state ->
              state.defaultHomeMap().entrySet().stream()
                  .collect(Collectors.toMap(e -> e.getKey().toString(), Map.Entry::getValue))
          ),
          Codec.unboundedMap(
              Codec.STRING,
              Codec.unboundedMap(Codec.STRING, PayTpData.CODEC)
          ).optionalFieldOf("namedHomes", Map.of()).forGetter(state ->
              state.homeMap.entrySet().stream().collect(Collectors.toMap(
                  e -> e.getKey().toString(), Map.Entry::getValue
              ))
          )
      ).apply(instance, PayTpHomeState::new)
  );

  public static final SavedDataType<PayTpHomeState> TYPE = new SavedDataType<>(
      Identifier.withDefaultNamespace(PERSISTENT_STATE_ID),
      PayTpHomeState::new,
      HOME_CODEC,
      DataFixTypes.PLAYER
  );

  private final Map<UUID, Map<String, PayTpData>> homeMap;

  public PayTpHomeState() {
    this.homeMap = new HashMap<>();
  }

  private PayTpHomeState(
      Map<String, PayTpData> legacyMap,
      Map<String, Map<String, PayTpData>> namedMap
  ) {
    this.homeMap = new HashMap<>();
    namedMap.forEach((uuid, homes) -> this.homeMap.put(
        UUID.fromString(uuid), new HashMap<>(homes)
    ));
    legacyMap.forEach((uuid, home) -> this.homeMap
        .computeIfAbsent(UUID.fromString(uuid), ignored -> new HashMap<>())
        .putIfAbsent("default", home));
  }

  // ====================================== //
  // ============= Home Setting =========== //
  // ====================================== //
  public void setHome(
      UUID player,
      String name,
      Vec3 pos,
      ResourceKey<Level> dimension
  ) {
    homeMap.computeIfAbsent(player, ignored -> new HashMap<>())
        .put(name, new PayTpData(dimension, pos));
    setDirty();
  }

  public void setHome(UUID player, Vec3 pos, ResourceKey<Level> dimension) {
    setHome(player, "default", pos, dimension);
  }

  public PayTpData getHome(UUID player) {
    return getHome(player, "default");
  }

  public PayTpData getHome(UUID player, String name) {
    Map<String, PayTpData> homes = homeMap.get(player);
    return homes == null ? null : homes.get(name);
  }

  public boolean hasHome(UUID player) {
    return hasHome(player, "default");
  }

  public boolean hasHome(UUID player, String name) {
    return getHome(player, name) != null;
  }

  public int homeCount(UUID player) {
    return homeMap.getOrDefault(player, Map.of()).size();
  }

  private Map<UUID, PayTpData> defaultHomeMap() {
    Map<UUID, PayTpData> defaults = new HashMap<>();
    homeMap.forEach((player, homes) -> {
      PayTpData home = homes.get("default");
      if (home != null) defaults.put(player, home);
    });
    return defaults;
  }
}
