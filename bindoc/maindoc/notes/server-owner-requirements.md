# Server-owner requirements implementation status

The corrected PayTp branch targets Minecraft `26.2` and uses the non-canonical fork version `2.2.0-kei.1-26.2`. The configurable credit thresholds, cooldowns, and command costs are implemented, with credits deducted only after a command succeeds. The implementation plan is recorded in [economy-implementation-plan.md](economy-implementation-plan.md).

## Existing implementation

- The branch already has fixed default request/random-teleport costs and persistent time-based credits.
- The branch already supports Ender Chest item deduction and hotbar-only cooldown sacrifices.
- The branch already returns a currency-unavailable message when item fallback cannot cover a cost.

Command thresholds, optional minimums, maximum caps, named-home limits, and warp pricing are now represented by the typed `economy` object in `config/paytp.json`. Credits are committed after successful teleport actions; request costs are committed after the request is successfully registered.

## Testing still required

The Gradle unit test suite and production build currently pass. A live server test is still required to verify command registration, generated configuration migration, SavedData persistence after restart, success-only deduction, and an actual Ender Chest payment.
