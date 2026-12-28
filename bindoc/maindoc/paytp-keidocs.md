# PayTp server-owner command guide

PayTp provides player teleport requests, random teleport, free warp travel, and persistent item-backed command costs. A command first consumes available free credits; if more cost remains, PayTp deducts the configured currency item from the player inventory and then the Ender Chest according to the payment settings.

## Default costs

| Command | Cost | Notes |
|---|---:|---|
| `/tpa <player>` | 1 | The requester pays when the request is sent. |
| `/tpahere <player>` | 1 | The requester pays when the request is sent. |
| `/tpaccept [player]` | 0 | Accepting never charges the receiver. |
| `/tpdeny [player]` | 0 | Denying is free. |
| `/tpcancel [player]` | 0 | Cancelling is free. |
| `/rtp` | 2 | Searches for a safe random location in the current dimension. |
| `/warp` | 0 | Opens the warp browser. |
| `/warp teleport <name>` | 0 | Teleports to an accessible active warp. |
| `/warp-back` | 0 | Returns to the most recent teleport location when available. |
| `/warp-list [page]` | 0 | Lists visible warps. |
| `/tpcooldown <item>` | 0 | Sacrifices one matching item from the hotbar to reduce cooldown. |

The request aliases and costs are configurable in `config/paytp.json` under `request` and `economy`. The older configured coordinate command remains available as `/ptp <x> <y> <z>` and may use the general JEXL item-price system.

## Credit recovery

Players receive one free credit after the configured amount of active in-game time, up to the configured maximum. The default is one credit every four in-game hours, capped at three credits. Only online time advances the cooldown; wall-clock time does not.

## Payment fallback

When free credits do not cover the command cost, the remainder is paid with the configured `price.currencyItem`. The default is diamond. PayTp checks the player inventory and Ender Chest when `price.deduction.allowEnderChest` is enabled, and it will not execute the command if the total available payment is insufficient.

If the player cannot provide the required currency, the command returns:

> Command not usable: you do not obtain ITEMCURRENCY to use this command.

`ITEMCURRENCY` is replaced with the configured currency item name.

## Cooldown sacrifices

The default suggestions are:

| Suggestion | Item consumed | Cooldown reduction |
|---|---|---:|
| `divine_fragment` | `minecraft:turtle_scute` | 5 hours |
| `diamond` | `minecraft:diamond` | 24 hour |

Only the nine hotbar slots are searched. Items in the main inventory or Ender Chest cannot be sacrificed for cooldown reduction.

## Warp subcommands

| Command | Purpose |
|---|---|
| `/warp` | Open the categorized warp browser. |
| `/warp create private <name>` | Create a private warp. |
| `/warp create public <name>` | Create a public warp. |
| `/warp create server <name>` | Create a permission-controlled server warp. |
| `/warp teleport <name>` | Teleport to a warp. |
| `/warp delete <name> [forced]` | Delete a warp, with `forced` for permitted server warps. |
| `/warp rename <name> <new_name>` | Rename an owned warp. |
| `/warp invite <name> <player>` | Invite a player to a private warp. |
| `/warp exclude <name> <player>` | Remove a private-warp invitation. |
| `/warp list [all\|public\|owned\|invited\|server] [page]` | List warps by category and page. |

## Other configured commands

| Command | Purpose |
|---|---|
| `/ptphelp` | Display the generated command guide. |
| `/ptp <x> <y> <z>` | Coordinate teleport in the current dimension. |
| `/ptp <dimension> <x> <y> <z>` | Cross-dimension coordinate teleport when enabled. |
| `/home [name]` | Teleport to a named home; blank uses `default`. |
| `/home set [name]` | Set or replace a named home. |
