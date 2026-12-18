# DregoraTP 0.1.0 (Alpha: milestones M1-M3)

Server-side teleport requests for Minecraft Forge 1.12.2 (RLCraft Dregora). Clients do not need the mod.

## Build
Requires JDK 8 and Gradle 4.9 (ForgeGradle 2.3).

    gradle wrapper --gradle-version 4.9     # once, or copy gradlew/gradle/ from the Forge 1.12.2 MDK
    ./gradlew setupDecompWorkspace
    ./gradlew build                         # jar in build/libs/
    ./gradlew runServer                     # test on a dev server (accept eula in run/eula.txt)

Drop the jar into the server's `mods/` folder. Config is created at `config/dregoratp/config.cfg`.

## Included so far
- `/tpa <player>`, `/tpahere <player>`
- `/tpaccept [player]`, `/tpdeny [player]` (no argument = most recent request)
- `/tpcancel [player]` (no argument = all your outgoing requests)
- `/dregoratp help|info|version`, and for OPs `requests` and `clear <player>`
- Clickable [ACCEPT] [DENY] buttons plus typed-command fallback
- 60 s expiry, max 3 outgoing and 3 incoming per player, duplicate/self-request blocking
- Requests cancelled on disconnect; everything keyed by UUID; temporary state cleared on server stop

## Not yet (later milestones)
Permissions (M4), cooldowns (M5), combat/countdown (M6), safe-location checks and cross-dimension (M7),
persistence, toggle and block (M8), reload and force-tp (M9). Accepting currently teleports instantly,
within the same dimension only.

## Manual test checklist (M1-M3)
- [ ] /tpa and /tpahere between two players, accept and deny via click and via typed command
- [ ] Request expires after the configured time and both players are told
- [ ] Duplicate, self, offline-target and 4th-request cases show clear errors
- [ ] /tpcancel notifies the receiver
- [ ] Disconnecting cancels requests and notifies the other player
- [ ] Different dimensions: teleport refused with a message
"# DregoraTP" 
