# PayTp 26.2 deployment flow

Run `./gradlew test` and `./gradlew build` with Java 25 or newer. The current non-canonical fork artifact is `pay-to-teleport-2.2.0-kei.1-26.2.jar`. Copy the remapped JAR from `build/libs/` into the Fabric server `mods/` directory, start the server once to generate `config/paytp.json`, then review the `economy` and `price.deduction` sections.

The server must run Minecraft `26.2`, Fabric Loader `0.19.3` or newer, and the matching Fabric API from `gradle.properties`.
