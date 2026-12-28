# PayTp economy contract

The economy is implemented as persistent server data keyed by player UUID. Free credits and cooldown progress are stored in the overworld SavedData store, so balances survive server restarts and do not depend on client state.

## Payment order

1. Determine the fixed command cost from `config/paytp.json`.
2. Check the spendable credits above `minCredits`.
3. Calculate the remaining item cost.
4. Count the configured currency in the player inventory and, when enabled, the Ender Chest.
5. Execute the command.
6. Commit the credit and item deduction only after the command succeeds.
7. If payment cannot be prepared, leave credits unchanged and return the currency-unavailable message.

The current defaults are `tpa=1`, `tpahere=1`, `rtp=2`, home teleport `1`, and an additional home `2`. Accept, deny, cancel, warp, warp-back, and warp-list are free by default.

## Cooldown

Online players accumulate one tick of progress per server tick. At `72,000` ticks, one four-hour default interval, one credit is granted until the configured maximum is reached. `minCredits` is the protected lower balance and defaults to zero. The progress and balance are persisted in `paytp_economy_state`.

## Ender Chest behavior

The economy delegates item counting and removal to the existing `PayTpCalculator` payment path. With `price.deduction.allowEnderChest=true`, Ender Chest currency is counted and deducted according to the configured Ender Chest and Shulker priorities.

## Homes and warps

Homes are named with `/home set [name]` and retrieved with `/home [name]`. The configured `maxHomes` prevents new names beyond the limit. Existing named homes use `additionalHomeCost`; the first home uses `setHomeCost`. Warp records persist a `free` property, and newly created warps inherit `warp.freeByDefault`.
