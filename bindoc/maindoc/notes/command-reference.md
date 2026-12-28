# PayTp command reference

This note is the command-level reference for the Pay-To-Teleport Fabric mod. It documents the registered command syntax, argument meanings, execution behavior, permissions, payment rules, and current default configuration for Minecraft `26.2`.

The command names in this document are the defaults. Every command name is read from `config/paytp.json` during server startup, so a server owner may rename or disable commands by setting the corresponding configuration field to a different name or an empty string.

> [!IMPORTANT]
> This document describes the current implementation. It does not describe commands that are planned but not registered by the mod.

## Command notation

| Notation | Meaning |
|---|---|
| `<argument>` | Required argument supplied by the command sender. |
| `[argument]` | Optional argument. |
| `a\|b` | One of the listed literal values. |
| `name` | A warp or home name. Names may be quoted when they contain whitespace or special characters. |
| `player` | An online player name suggested by the server command tree. |
| `page` | A positive integer page number. The first page is `1`. |
| `dimension` | A Minecraft dimension accepted by Brigadier's dimension argument parser. |
| `position` | A Minecraft `x y z` vector accepted by Brigadier's position argument parser. |

Commands are player-facing server commands. A command issued from a console or another non-player source returns no player action because the implementation requires a `ServerPlayer` for teleport, home, request, and payment operations.

## `/ptphelp`

### Syntax

```text
/ptphelp
```

### Purpose

Displays the configured PayTp command guide to the executing player. The output is generated from the active command names, including whether cross-dimension coordinate teleportation is enabled.

### Arguments

This command has no arguments.

### Configuration

| Field | Default | Effect |
|---|---|---|
| `general.helpCommand` | `ptphelp` | Command literal registered for the help guide. |

Set `general.helpCommand` to an empty string to disable registration.

## Coordinate teleport: `/ptp`

### Syntax

```text
/ptp <x> <y> <z>
/ptp <dimension> <x> <y> <z>
```

The literal `/ptp` is configurable through `teleport.coordinateCommand`.

### Arguments

| Argument | Definition |
|---|---|
| `<x> <y> <z>` | Target position in the executing player's current dimension. Relative and absolute coordinates follow Minecraft's vector argument rules. |
| `<dimension>` | Target dimension for a cross-dimension teleport. |

### Behavior

The first form teleports within the current dimension. The second form is registered only when `teleport.allowCrossDim` is `true`. The command uses the general JEXL price algorithm under `price.algorithm`, rather than the fixed `economy.commandCosts` values used by request, random teleport, home, and paid warp travel.

If `general.safeTeleport` is enabled, the destination is checked and a nearby safe position is selected within `general.safeTeleportRange` when necessary. The command does not execute when the configured payment cannot be prepared or the destination cannot be resolved.

### Configuration

| Field | Default | Effect |
|---|---:|---|
| `teleport.coordinateCommand` | `ptp` | Command literal. Empty disables coordinate teleport. |
| `teleport.allowCrossDim` | `true` | Registers the dimension form when true. |
| `price.currencyItem` | `minecraft:diamond` | Item used by the price system when payment is required. |
| `price.minPrice` | `1` | Lower bound accepted for calculated prices. |
| `price.maxPrice` | `64` | Upper bound accepted for calculated prices. |

## Teleport requests

Requests create a pending relationship between two online players. The request sender pays when the request is successfully registered; accepting the request does not charge the receiver again.

### `/tpa <player>`

```text
/tpa <player>
```

`<player>` is the online player who should receive the request. The sender is the player who will teleport to the target after acceptance.

The sender cannot target themself. The request expires after `request.expireTime` seconds. On acceptance, the sender is teleported to the target's current position. The default economy cost is `1` credit or currency item.

### `/tpahere <player>`

```text
/tpahere <player>
```

`<player>` is the online player who should receive the request. The target is the player who will teleport to the sender after acceptance.

The sender cannot target themself. The request expires after `request.expireTime` seconds. On acceptance, the target is teleported to the sender's position captured when the request was created. The default economy cost is `1` credit or currency item.

### `/tpaccept [player]`

```text
/tpaccept
/tpaccept <player>
```

`<player>` identifies the request sender. When omitted, the implementation accepts the latest request available to the receiver. Acceptance is free and does not consume credits or currency.

### `/tpdeny [player]`

```text
/tpdeny
/tpdeny <player>
```

`<player>` identifies the request sender. When omitted, the implementation denies the latest request available to the receiver. Denial is free.

### `/tpcancel [player]`

```text
/tpcancel
/tpcancel <player>
```

`<player>` identifies the request target. When omitted, the implementation cancels the latest request created by the sender. Cancellation is free.

### Request configuration

| Field | Default | Effect |
|---|---|---|
| `request.requestCommand.toCommand` | `tpa` | Request-to-player command. |
| `request.requestCommand.hereCommand` | `tpahere` | Request-player-here command. |
| `request.requestCommand.acceptCommand` | `tpaccept` | Accept command. |
| `request.requestCommand.denyCommand` | `tpdeny` | Deny command. |
| `request.requestCommand.cancelCommand` | `tpcancel` | Cancel command. |
| `request.expireTime` | `10` | Request lifetime in seconds. |
| `economy.commandCosts.tpa` | `1` | Fixed cost for sending a `tpa` request. |
| `economy.commandCosts.tpahere` | `1` | Fixed cost for sending a `tpahere` request. |

> [!NOTE]
> A request is charged when it is registered, not when it is accepted. A denied, cancelled, or expired request therefore does not refund the original charge.

## Back teleport: `/warp-back`

### Syntax

```text
/warp-back
```

The literal is configurable through `back.backCommand`.

### Behavior

The command pops the most recent stored teleport destination for the player and teleports them there. If no previous location exists, the command reports that back teleportation is unavailable. If the teleport fails, the location is returned to the back stack so it is not lost.

Back travel is free and does not consume economy credits or currency. The stack is limited by `back.maxBackStack`.

| Field | Default | Effect |
|---|---:|---|
| `back.backCommand` | `warp-back` | Command literal. |
| `back.maxBackStack` | `10` | Maximum stored back locations per player. |

## Homes

The default home command is `/home`. A home is a named persistent position owned by the player who created it.

### `/home [name]`

```text
/home
/home <name>
```

`<name>` selects a named home. If omitted, the name `default` is used. The player must already have the selected home. Teleporting to a home uses `economy.commandCosts.home`, defaulting to `1`.

### `/home set [name]`

```text
/home set
/home set <name>
```

`<name>` selects the home slot to create or replace. If omitted, the name `default` is used.

Creating a new home is limited by `economy.homeCosts.maxHomes` and uses `setHomeCost`. Replacing an existing home uses `additionalHomeCost`. The home is only written after payment preparation succeeds; the configured payment is committed after the home position is stored.

| Field | Default | Effect |
|---|---:|---|
| `home.homeCommand` | `home` | Command literal. |
| `home.setRespawnPoint` | `false` | Also sets the player's respawn point when a home is set. |
| `economy.commandCosts.home` | `1` | Cost to teleport to a home. |
| `economy.homeCosts.maxHomes` | `3` | Maximum number of home names. |
| `economy.homeCosts.setHomeCost` | `1` | Cost to create a new home. |
| `economy.homeCosts.additionalHomeCost` | `2` | Cost to replace an existing home. |

## Warps

Warps are persistent beacon-backed destinations. Warp names are parsed as one or more command tokens and may be quoted. Suggestions are supplied by the server for visible, owned, or invited warp names where applicable.

> [!NOTE]
> The [original project README](../../../README.md#credits) credits the **Beacon Waypoint** mod as the reference for waypoint logic. PayTp implements the same central idea locally: a player creates a waypoint while standing in an active beacon beam, the beacon remains associated with that waypoint, and beacon state controls whether the waypoint remains usable.

### Beacon waypoint setup

Use the following procedure for a player-owned private or public warp:

1. Build and activate a vanilla beacon so it emits a beam.
2. Stand above the beacon on the same `x` and `z` coordinates. The command scans downward from the player's block position for the first beacon below them.
3. Keep the beam active and run `/warp create private <name>` or `/warp create public <name>`.
4. PayTp stores two positions: the player's current position as the teleport destination and the beacon's block position as the warp's monitoring anchor.
5. Keep the beacon present and emitting a beam while the warp is in use.

The beacon itself is not the teleport destination. It is the activation and health signal for the waypoint; players teleport to the position where the creator ran the create command. A missing beacon removes the associated warp immediately. If the beacon remains present but stops emitting a beam, the warp becomes inactive after the configured inactivity threshold.

The `server` warp variant is different: it is created by a player with the required permission at their current position and does not bind to a beacon. Beacon monitoring therefore does not remove or disable a server warp.

### `/warp`

```text
/warp
```

Opens the warp browser for the executing player. The browser lists warps available to that player and uses the same teleport callback as `/warp teleport <name>`.

### `/warp create`

```text
/warp create private <name>
/warp create public <name>
/warp create server <name>
```

| Argument | Definition |
|---|---|
| `private` | Creates a warp accessible to its owner and explicitly invited players. |
| `public` | Creates a warp accessible to every player. |
| `server` | Creates a server warp. This branch requires the configured server-warp permission. |
| `<name>` | Greedy warp name. Quoting is recommended for names containing spaces. |

The player must be standing in an active beacon beam. The name must not already exist. Warp creation itself has no configured economy charge. New warps use `economy.warpCosts.freeByDefault` as their initial free-travel property.

### `/warp teleport <name>`

```text
/warp teleport <name>
```

`<name>` identifies a visible, active warp. Locked or inactive warps cannot be used. Free warps do not charge the player. A non-free warp uses `economy.warpCosts.defaultCost`, defaulting to `1`.

### `/warp delete <name> [forced]`

```text
/warp delete <name>
/warp delete <name> forced
```

`<name>` identifies the warp to remove. The ordinary form allows an owner to delete their own non-server warp. The literal `forced` is only valid for a player with the configured server-warp permission and allows deletion of server warps or another player's warp according to the manager's permission rules.

### `/warp rename <name> <new_name>`

```text
/warp rename <name> <new_name>
```

`<name>` is the existing owned warp. `<new_name>` is its replacement name. The command requires ownership and uses the quoted-token parser, so both names may be quoted when necessary.

### `/warp invite <name> <player>`

```text
/warp invite <name> <player>
```

`<name>` is an owned private warp and `<player>` is the online player to invite. Invitations are only meaningful for private warps. The owner cannot create a duplicate invitation.

### `/warp exclude <name> <player>`

```text
/warp exclude <name> <player>
```

`<name>` is an owned private warp and `<player>` is the invited player to remove. The owner cannot exclude themself, and the target must already be invited.

### `/warp list`

```text
/warp list [page]
/warp list all [page]
/warp list public [page]
/warp list server [page]
/warp list owned [page]
/warp list invited [page]
```

| Filter | Returned set |
|---|---|
| omitted or `all` | All warps visible to the player, or all warps for the `all` manager view. |
| `public` | Public warps. |
| `server` | Server warps. |
| `owned` | Warps owned by the executing player. |
| `invited` | Private warps to which the executing player was invited. |
| `<page>` | Positive page number; omitted means page `1`. |

The standalone `/warp-list [page]` command is an alias for the first-page or selected-page list operation. Its literal is configurable through `economy.warpListCommand`.

### Warp configuration

| Field | Default | Effect |
|---|---:|---|
| `warp.warpCommand` | `warp` | Main warp command literal. |
| `warp.serverWarpPermission` | `2` | Minimum permission level for server-warp administration. |
| `warp.autoDeleteInactiveWarps` | `false` | Whether an inactive beacon-backed warp is removed automatically. |
| `warp.maxInactiveTicks` | `100` | Inactivity threshold in server ticks. |
| `warp.checkPeriodTicks` | `20` | Beacon check interval in server ticks. |
| `economy.warpCosts.freeByDefault` | `true` | Initial free property for newly created warps. |
| `economy.warpCosts.defaultCost` | `1` | Cost for a non-free warp teleport. |

### Beacon lifecycle

PayTp checks beacon-backed warps periodically. `warp.checkPeriodTicks` controls how often the check runs, and `warp.maxInactiveTicks` controls how long an inactive beam may remain before the warp is considered inactive. With `warp.autoDeleteInactiveWarps=true`, an inactive warp is removed after that threshold; with it set to `false`, the warp remains stored but cannot be teleported to until the beacon emits a beam again.

If the beacon block itself is missing, PayTp removes the warp without waiting for the inactivity threshold. When an inactive beam is restored before automatic deletion, the warp becomes active again.

## Random teleport: `/rtp`

### Syntax

```text
/rtp
```

The literal is configurable through `economy.randomTeleportCommand`.

### Behavior

The command selects a random horizontal location between `128` and `1024` blocks from the player's current position, tries up to `16` candidates, and checks each candidate with the safe-destination logic. The teleport remains in the player's current dimension.

The default cost is `2`, controlled by `economy.commandCosts.randomTeleport`. If no safe destination is found, the command fails without applying a payment.

## Warp list alias: `/warp-list`

### Syntax

```text
/warp-list
/warp-list <page>
```

`<page>` is a positive integer and defaults to `1`. The command lists visible warps and is equivalent to `/warp list [page]` without a category filter.

## Cooldown sacrifice: `/tpcooldown`

### Syntax

```text
/tpcooldown <item>
```

`<item>` is a configured sacrifice suggestion, not an arbitrary item identifier. The command suggests values from `economy.sacrifices[].suggestion`.

When the suggestion matches a configured sacrifice, PayTp searches only the player's nine hotbar slots for the configured item. On success, it consumes one item and reduces the online-time credit cooldown by the configured number of in-game hours. Items in the main inventory and Ender Chest are not accepted for this command.

| Field | Default |
|---|---|
| `economy.cooldownCommand` | `tpcooldown` |
| `economy.sacrifices[0].suggestion` | `divine_fragment` |
| `economy.sacrifices[0].item` | `minecraft:turtle_scute` |
| `economy.sacrifices[0].cooldownReductionHours` | `5` |
| `economy.sacrifices[1].suggestion` | `diamond` |
| `economy.sacrifices[1].item` | `minecraft:diamond` |
| `economy.sacrifices[1].cooldownReductionHours` | `24` |

## Credits and payment

### Credit recovery

Online players accumulate active server time. Every `creditIntervalHours` in-game hours, one credit is granted until `maxCredits` is reached. The default interval is `4` hours, with a minimum balance of `0` and a maximum balance of `3`.

| Field | Default | Definition |
|---|---:|---|
| `economy.creditIntervalHours` | `4` | In-game hours required for one recovered credit. |
| `economy.minCredits` | `0` | Protected lower balance; credits are not spent below this value. |
| `economy.maxCredits` | `3` | Maximum stored credit balance. |

### Payment order

For fixed-cost commands, PayTp first prepares a payment plan using available credits above `minCredits`. Any remaining amount is checked against the configured currency item. If the player cannot cover the remaining amount, the command is rejected before the operation is executed.

When the operation succeeds, PayTp consumes the planned item amount and then consumes the planned credits. The configured `price.deduction` flags control whether inventory, Ender Chest, and shulker storage are eligible for currency deduction.

> [!WARNING]
> A player who has neither enough spendable credits nor enough configured currency receives a currency-unavailable message and the command does not execute.

The default currency is `minecraft:diamond`. The implementation's message resolves the configured item name at runtime; it is not limited to diamonds.

## Configuration reference

The generated JSON is written to `<server>/config/paytp.json`. Missing fields are recursively populated from the mod defaults during startup.

| Section | Controls |
|---|---|
| `general` | Language, help command, safe teleport, and effects. |
| `teleport` | Coordinate command and cross-dimension coordinate teleport. |
| `request` | Request command names and expiration time. |
| `home` | Home command and respawn-point behavior. |
| `back` | Back command and history size. |
| `warp` | Warp command, permission, beacon checks, and inactivity handling. |
| `price` | Coordinate/script price, currency item, and storage deduction flags. |
| `economy` | Fixed command costs, credits, home costs, warp costs, and sacrifices. |

> [!NOTE]
> The command registration is performed during server startup. After changing command names or disabling a command in `paytp.json`, restart the server so the command tree is rebuilt.

## Related bindoc references

- [PayTp server-owner command guide](../paytp-keidocs.md)
- [Payment flow](../flows/payment-flow.md)
- [Economy contract](./economy-contract.md)
- [Server-owner requirements](./server-owner-requirements.md)
