# Configurable credit economy implementation plan

This plan records the server owner’s clarified rule: a player’s credit balance increases from active in-game time, each command checks a configurable threshold, and credits are deducted only after the command succeeds. All thresholds, cooldowns, optional minimums, maximum caps, command costs, home limits, and warp pricing must be configurable through the server’s `config/paytp.json`.

## Confirmed rules

1. `X` is a persistent per-player credit balance.
2. `X` increases by one after the configured number of active in-game hours.
3. `=>` means greater than or equal to.
4. A successful paid action deducts its configured cost.
5. A failed or unavailable action does not deduct credits.
6. `minCredits` is optional and defaults to zero; `maxCredits` prevents unlimited accumulation.
7. Server configuration is the source of truth; client Mod Menu is not required.

## Planned configuration

```json
{
  "economy": {
    "creditIntervalHours": 4,
    "minCredits": 0,
    "maxCredits": 3,
    "commandCosts": {
      "tpa": 1,
      "tpahere": 1,
      "home": 1,
      "rtp": 2
    },
    "warp": {
      "freeByDefault": true,
      "defaultCost": 1
    },
    "homes": {
      "maxHomes": 3,
      "setHomeCost": 1,
      "additionalHomeCost": 2
    }
  }
}
```

## Implementation stages

| Stage | Deliverable |
|---|---|
| 1 | Extend typed configuration, defaults, validation, and migration. |
| 2 | Add success-only credit reservation/commit behavior. |
| 3 | Apply configurable costs to requests, random teleport, home, and warp operations. |
| 4 | Add multiple-home limits and per-home cost calculation. **Implemented.** |
| 5 | Add warp `free` metadata and paid-warp handling. **Implemented.** |
| 6 | Add admin reload/status feedback and update command documentation. |
| 7 | Run tests/build and create a clean bindoc snapshot. |

## Compatibility constraints

The implementation must remain compatible with Minecraft `26.2`, preserve existing saved economy data, keep Ender Chest deduction available through `price.deduction.allowEnderChest`, and avoid charging a player when destination resolution or command execution fails.
