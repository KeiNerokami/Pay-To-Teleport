# PayTp bindoc

This bindoc documents the corrected Minecraft 26.2 branch of the Pay-To-Teleport Fabric mod. It records the implemented server-owner economy, command contract, payment path, and verification status.

## Project facts

- Minecraft: `26.2`
- Fabric Loader: `0.19.3`
- Java: `25` or newer
- Mod ID: `pay-to-teleport`
- Current mod version: `2.2.0-kei.1-26.2`
- Configuration: `<server>/config/paytp.json`

The generated configuration contains the existing `general`, `teleport`, `request`, `home`, `back`, `warp`, and `price` sections plus the configurable `economy` section. The economy section controls credit interval, minimum and maximum credits, fixed command costs, home limits, warp pricing, and hotbar sacrifice items. The full example is maintained in the project [README](../README.md#configuration).

## Documentation map

- [`maindoc/paytp-keidocs.md`](maindoc/paytp-keidocs.md) — complete command list and short behavior guide
- [`maindoc/notes/command-reference.md`](maindoc/notes/command-reference.md) — rigorous command and argument reference
- [`maindoc/notes/economy-contract.md`](maindoc/notes/economy-contract.md) — credit and payment rules
- [`maindoc/notes/server-owner-requirements.md`](maindoc/notes/server-owner-requirements.md) — implemented owner requirements and test status
- [`maindoc/notes/economy-implementation-plan.md`](maindoc/notes/economy-implementation-plan.md) — configurable credit economy implementation plan
- [`maindoc/flows/payment-flow.md`](maindoc/flows/payment-flow.md) — command payment sequence
- [`deploy-flow.md`](deploy-flow.md) — build and installation
- [`testdoc/test-runs/initial-baseline.md`](testdoc/test-runs/initial-baseline.md) — verification record

> [!IMPORTANT]
> Credits to the orignal mod repository [Pay To Teleport](https://github.com/DwellersMC/Pay-To-Teleport) and its creator. This modified version is requested upon an individual that requires the mods modification to match their server theme/niche 