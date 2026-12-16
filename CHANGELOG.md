# Changelog

All notable changes to GriefLogger are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [2.0.0-PR1] - 2026-12-16

### Changed
- Backported GriefLogger from Minecraft 1.21.1 to Minecraft 1.20.1 across Fabric and Forge:
  - Replaced the NeoForge module with a Forge module for Forge `47.4.29`.
  - Updated dependencies to Fabric API `0.92.13+1.20.1` and Fabric Loader `0.20.1`, with Parchment `2023.09.03` parameter names.
  - Updated the build to Java 17, Gradle `8.14.9`, Fabric Loom `1.10.5`, ModDevGradle `2.0.150` (`legacyforge`), and Shadow `9.2.2`.
  - Updated DAQEM library dependencies to Knot `2.0.0-PR1`, UILib `2.0.0-PR1`, and YAMLConfig `2.0.0-PR1`.
  - Updated `supported_minecraft_versions` to `1.20.1` and the GitHub Actions branch triggers (`publish.yml` → `1.20.1`, `publish-snapshot.yml` → `1.20.1-snapshot`, `test.yml` → both).
- The Forge jar is the shaded jar remapped to SRG names, with a mixin refmap.
- Items are stored with their NBT tag instead of their data components. Databases from GriefLogger 1.2.x for Minecraft 1.20.1 are not migrated: their items are shown without a tag.
- Forge clients can join without GriefLogger installed, as on Fabric.
- Moved the mixins to their Minecraft 1.20.1 targets. Item breaks are logged from one mixin on both loaders, because `ItemStack#hurtAndBreak` is the same on Fabric and Forge.
- Filled buckets are logged from the block that is picked up. Buckets of Forge mods do not always know their fluid, so the access widener and access transformer for it are removed.
- The SQLite and MySQL drivers are no longer listed as dependencies of the published Fabric and Forge artifacts, because their jars already contain them.
- The published jars contain the GriefLogger license.

### Fixed
- Taking one of several equal stacks without a tag out of a container is logged. These stacks were not added up, so the change was missed.

## [9.1.0-PR2] - 2026-12-15

### Changed
- Updated Knot to `9.2.0-PR2` and YAMLConfig to `9.1.0-PR3`.
- GriefLogger only loads on dedicated servers. The Fabric mod is marked as server-only, all mixins are server mixins, and NeoForge clients no longer need Knot for it.
- The protobuf classes of the MySQL driver are relocated to `gl_protobuf`, so they cannot conflict with other mods. The jars no longer register the database drivers as services, because that would let other mods connect through them.

### Fixed
- Chats, commands, containers, items and sessions now get their coordinate index in SQLite. All tables used the same index name, so only blocks had one. Existing databases get the missing indexes on the next start.
- Playing in singleplayer with GriefLogger installed no longer runs its logging without a database. A server that cannot open its database no longer collects log entries in memory.
- Breaking an item on Fabric is logged correctly with Unbreaking, and the durability advancement trigger only fires once per hit.
- Wind charges and other explosions that only trigger blocks are no longer logged as breaking them.
- Looking up an item from a removed mod shows its id, instead of a message that cannot be sent to the player.
- Using a goat horn or a brush is no longer logged as consuming it, and spectators clicking an armor stand are no longer logged.
- `./gradlew clean build` works as one command again.

## [9.1.0-PR1] - 2026-12-15

### Changed
- Backported GriefLogger from Minecraft 26.4 to Minecraft 1.21.1 across Fabric and NeoForge:
  - Updated dependencies to Fabric API `0.116.19+1.21.1`, NeoForge `21.1.268`, and NeoForm `1.21.1-20240808.144430`, with Parchment `2024.11.17` parameter names.
  - Updated the build to Java 21 and Fabric Loom `1.17.21` (`net.fabricmc.fabric-loom-remap`).
  - Updated DAQEM library dependencies to Knot `9.2.0-PR1`, UILib `9.1.0-PR2`, and YAMLConfig `9.1.0-PR2`.
  - Updated `supported_minecraft_versions` to `1.21.1` and the GitHub Actions branch triggers (`publish.yml` → `1.21.1`, `test.yml` → `1.21.1-dev`), and added `publish-snapshot.yml` for the `1.21.1-snapshot` branch.
- The Fabric jar is now the shaded jar remapped to intermediary, with a mixin refmap. The check that loads the relocated SQLite natives runs on that jar.
- The NeoForge `jar` and `shadowJar` tasks no longer write to the same file, so the shaded jar is always the one that is published.
- NeoForge development runs add the SQLite and MySQL drivers as libraries, and the `org.sqlite` overrides only go into the shaded jar, because NeoForge 21.1 rejects packages that are split between a mod and a library.
- Moved the mixins to their Minecraft 1.21.1 targets:
  - Explosions are logged from `Explosion#finalizeExplosion`, because `ServerExplosion` does not exist.
  - Potions, milk buckets and ominous bottles have their own `finishUsingItem`, so the consume mixin also targets those items.
  - Death drops go through `ServerPlayer#drop`, so the separate `LivingEntity` mixin is removed.
  - The armor stand mixin targets `interactAt`, and the NeoForge item break mixin targets the `LivingEntity` overload of `hurtAndBreak`.
- Commands use Brigadier's argument types and operator levels (`Commands.LEVEL_GAMEMASTERS`) again.

## [23.1.0] - 2026-12-13

### Added
- Added `mc-test` cases for tab completion, the command log, and the operator requirement of the `/grieflogger` commands.

### Changed
- Ported GriefLogger from Minecraft 26.3 to Minecraft 26.4 across Fabric and NeoForge:
  - Updated dependencies to Fabric API `0.169.4+26.4`, NeoForge `26.4.0.28-beta`, and NeoForm `26.4-1`.
  - Updated the build to Fabric Loom `1.20.2` and Gradle `9.9.4`.
  - Updated DAQEM library dependencies to Knot `23.2.12`, UILib `23.1.0`, and YAMLConfig `23.1.0`.
  - Updated `supported_minecraft_versions` to `26.4` and the GitHub Actions branch triggers (`publish.yml` → `26.4`, `test.yml` → `26.4-dev`).
- Migrated the commands to the Minecraft 26.4 command API, which refuses to start the server with the old types:
  - Requirements now use Knot's `PermissionsService#require` instead of lambdas.
  - Arguments now use `StringArgument` and `IntegerArgument` instead of Brigadier's `StringArgumentType` and `IntegerArgumentType`.
  - Suggestions now use `SuggestionProviders.serverOnly` and `SuggestionContext` instead of the removed `SharedSuggestionProvider`.
- Player commands are now logged from a `Commands.performCommand` mixin. Knot's `COMMAND_PERFORM` event no longer holds the player that ran the command.
- `/grieflogger` commands run by the console or a command block on behalf of a player (e.g. `/execute as`) are now checked against the permission level of that source instead of the player's permission nodes.

### Fixed
- The `grieflogger.command` permission nodes can now be granted and denied by permission managers on NeoForge. Before, only the operator level counted there.

## [22.1.0] - 2026-12-13

### Added
- Added an in-game `mc-test` suite that plays real actions on Fabric and NeoForge and checks the rows written to SQLite.

### Changed
- Ported GriefLogger from Minecraft 26.2 to Minecraft 26.3 across Fabric and NeoForge:
  - Updated dependencies to Fabric API `0.169.0+26.3`, Fabric Loader `0.20.1`, NeoForge `26.3.0.119`, NeoForm `26.3-1`, and ModDevGradle `2.0.150`.
  - Updated DAQEM library dependencies to Knot `22.2.11`, UILib `22.1.0`, and YAMLConfig `22.1.1`.
  - Updated `supported_minecraft_versions` to `26.3` and the GitHub Actions branch triggers (`publish.yml` → `26.3`, `test.yml` → `26.3-dev`).
- Updated the Enderman mixins for the `EnderMan` → `Enderman` rename and for block placement moving from `Level.setBlock` to `Level.setBlockAndUpdate`.
- Updated the `ServerPlayer.drop` mixin for the new `Prediction` parameter, and the item break mixin for `Consumer<ItemStack>`.
- Added explicit JVM descriptors to overloaded mixin selectors in `MixinServerPlayer`, `MixinArmorStand`, and `MixinBucketItem`, and raised the mixin `compatibilityLevel` to `JAVA_25`.

### Fixed
- Items dropped on death are still logged. Minecraft 26.3 no longer sends them through `ServerPlayer.drop`, so they are now logged from `LivingEntity.createItemStackToDrop`.
- Tools and armor that break are now logged on NeoForge.
- Eating and drinking now log the one item that was used. Before, the amount left in the stack was logged, and the last item of a stack was logged as air.

## [21.1.8] - 2026-12-13

The SQLite fix was also released as 20.1.5 for Minecraft 26.1.2.

### Changed
- Updated Fabric Loom to `1.16.3`.

### Fixed
- Fixed bundled SQLite native libraries that were damaged by Git line ending conversion.

## [21.1.7] - 2026-09-13

### Removed
- Removed the Docker test setup that was added in 21.1.6.

## [21.1.6] - 2026-09-13

### Added
- Added a Docker setup to test the server on multiple operating systems.

## [21.1.5] - 2026-08-27

### Fixed
- Improved how the relocated SQLite native libraries are processed.

## [21.1.4] - 2026-08-03

Also released as 20.1.4 for Minecraft 26.1.2.

### Fixed
- Fixed binary handling in the script that patches the SQLite native libraries.

## [21.1.3] - 2026-08-03

Also released as 20.1.3 for Minecraft 26.1.2.

### Fixed
- Fixed the relocation paths of the bundled SQLite and MySQL drivers.

## [21.1.2] - 2026-08-02

Also released as 20.1.2 for Minecraft 26.1.2.

### Changed
- Arrow logging now reads the pickup item through Knot's `IAbstractArrow` instead of an access widener.

## [21.1.1] - 2026-08-02

Also released as 20.1.1 for Minecraft 26.1.2.

### Changed
- Updated Knot to `21.2.2`, SQLite JDBC to `3.53.2.1`, and MySQL Connector/J to `9.7.0`.

## [21.1.0] - 2026-07-30

### Changed
- Ported to Minecraft 26.2.

## [20.1.0] - 2026-07-29

### Changed
- Ported to Minecraft 26.1.2, which requires Java 25.
- Replaced the Architectury API dependency with Knot.
- Updated the Shadow plugin and moved native library relocation to a `ResourceTransformer`.

## [19.1.1] - 2026-06-09

### Added
- Added Simplified Chinese (`zh_cn`) translations.

## [19.1.0] - 2026-02-19

### Changed
- Improved the Gradle setup and updated YAMLConfig and UILib to `19.1.0`.

### Fixed
- Fixed the publish workflow.

## [19.0.5] - 2026-02-02

### Added
- Added logging for blocks changed by TNT, creepers, and endermen.

### Fixed
- Fixed the database keep-alive still being sent while the server is paused.

## [19.0.4] - 2026-02-01

### Fixed
- Fixed how item components are serialized to NBT.

## [19.0.3] - 2025-12-28

### Fixed
- Fixed the JVM not stopping after the server shuts down.
- Fixed the bundled SQLite `ProcessRunner` class being flagged.

## [19.0.2] - 2025-12-23

### Fixed
- Fixed translations on NeoForge.

## [19.0.1] - 2025-12-22

### Fixed
- Fixed a `java.sql.Driver` error.

## [19.0.0] - 2025-12-20

### Added
- Added permission support for commands.
- Added armor stand logging.
- Added server-side translations, so clients do not need the mod to see translated messages.
- Added database dialects to support SQLite and MySQL.

### Changed
- Ported to Minecraft 1.21.11.
- Relocated the bundled SQLite and MySQL drivers to avoid conflicts with other mods.
- Improved filter parsing in the lookup command.
- Moved the project to a new Gradle setup.

### Fixed
- Fixed action filtering in the lookup command.
- Fixed lag caused by preparing bulk inserts on the main thread.
- Fixed class loader issues in worker threads.

## [1.2.10] - 2026-07-31

Released for Minecraft 1.21.1 only.

### Changed
- Updated dependencies and replaced deprecated Gradle plugins.
- Improved how container transactions are handled.

## [1.2.9] - 2025-10-14

Released for Minecraft 1.21.1, 1.21.6, and 1.21.9. The same change was released as 1.2.8 for Minecraft 1.21.4 and 1.21.5.

### Removed
- Removed a leftover debug log line.

## [1.2.8] - 2025-10-03

### Changed
- Ported to Minecraft 1.21.9.

### Fixed
- Fixed a mixin error on NeoForge.

## [1.2.7] - 2025-09-25

### Added
- Added logging for filling and emptying buckets.

## [1.2.6] - 2025-07-11

### Changed
- Ported to Minecraft 1.21.6 (released on 2025-09-08).

## [1.2.5] - 2025-02-18

### Changed
- Ported to Minecraft 1.21.5 (released on 2025-03-26).

### Fixed
- Fixed support for modded materials.

## [1.2.4] - 2025-02-17

### Fixed
- Fixed a single-player crash when shooting an arrow.

## [1.2.3] - 2025-02-10

### Added
- Added Traditional Chinese (`zh_tw`) translations.

### Fixed
- Fixed GriefLogger not working on NeoForge.

## [1.2.2] - 2025-01-20

### Added
- Added more blocks to interaction logging.

### Fixed
- Fixed item drop logging.
- Fixed an `IllegalAccessException` when reading double chests.

## [1.2.1] - 2025-01-14

### Changed
- Ported to Minecraft 1.20.6, with a first Minecraft 1.21.4 version on 2025-01-15 (both released as 1.2).

### Removed
- Removed a debug log message.

## [1.2] - 2025-01-10

### Added
- Added a keep-alive query that keeps the database connection open.

### Changed
- Updated the SQLite and MySQL drivers.
- GriefLogger now shuts down when it cannot connect to the database.

### Fixed
- Fixed double chest support.
- Fixed chest interactions in the lookup command.
- Fixed lookups for the kill action.

## [1.1.5] - 2024-10-21

### Added
- Added automatic reconnecting to the database.

### Fixed
- Fixed a thread pool crash during large edits.

## [1.1.4] - 2024-02-13

### Changed
- The lookup command now runs asynchronously.
- Added coordinate indexes to the database tables to speed up lookups.

## [1.1.3] - 2024-02-10

### Added
- Added a database queue that inserts multiple entries at once.

## [1.1.2] - 2024-02-04

### Changed
- The config library is no longer required on the client.

## [1.1.1] - 2024-02-03

### Fixed
- Fixed the config syncing to clients.

## [1.1] - 2024-02-02

### Changed
- Made GriefLogger fully server-side.

## [1.0.2] - 2024-02-02

### Removed
- Temporarily removed the user filter, because it needs database data on the client.

### Fixed
- Fixed an `org.slf4j` error.

## [1.0.1] - 2024-01-28

### Fixed
- Fixed GriefLogger not working when only installed on the server.

## [1.0] - 2024-01-24

### Added
- Initial release for Minecraft 1.20.1.
- Added logging for player sessions, block changes and interactions, kills, container transactions, and items.
- Added inspect mode and the lookup command with filters and pages.
- Added SQLite and MySQL support.
