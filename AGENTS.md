# Agent guidance

CoordinateOffset is a Minecraft Paper plugin that obfuscates each player's X/Z coordinates by translating packets between the server and client. Correctness includes preventing coordinate leaks while preserving normal gameplay.

## Working with the maintainer

- Investigate first. Before substantive edits, describe the proposed approach, affected areas, and relevant tradeoffs, then wait for approval. Small, obvious fixes can proceed without approval.
- Keep work focused on the requested task. Mention unrelated findings separately.
- Decide compatibility questions case by case. Explain the consequences for API consumers, existing configurations and stored offsets, and supported Minecraft versions before implementing a substantive change.
- Discuss adding any external dependency with the maintainer first. Keep dependency updates relevant to the task.
- Update relevant documentation when behavior changes. Change `CHANGELOG.md`, bump versions, commit, tag, push, publish, or release only when explicitly requested.
- Finish by explaining what changed, what automated checks ran, and which specific in-game checks remain for the maintainer. Report blocked or skipped checks accurately.

## Repository map

- `api/`: Published extension API, offset types, provider contracts, configuration interfaces, and platform abstractions. Its Maven artifact is `com.jtprince.coordinateoffset:coordinateoffset-api`.
- `core/`: Provider selection, offset generation and storage, configuration and migration, command logic, and PacketEvents packet translation.
- `paper/`: Plugin entry point, Bukkit events, platform adapters, packet interception, immediate offset swaps, world border obfuscation, and the distributable plugin JAR. Paper internals are accessed through paperweight.
- `example-api-plugin/`: Example API consumer and custom provider; check it when changing extension interfaces.
- `scripts/` and `.run/`: Local Paper server setup helpers and IntelliJ run configuration. Server working directories under `run-*` are ignored.

Preserve these responsibilities. Prefer the existing adapters when sharing logic between core and Paper rather than introducing more platform coupling.

## Where to look before changing code

- Read `README.md` and `CONTRIBUTING.md` for the project's purpose, configuration concepts, and contribution guidance.
- Consult the GitHub wiki for user-facing contracts: [Configuration Guide](https://github.com/joshuaprince/CoordinateOffset/wiki/Configuration-Guide), [Configuration Examples](https://github.com/joshuaprince/CoordinateOffset/wiki/Configuration-Examples), [Commands and Permissions](https://github.com/joshuaprince/CoordinateOffset/wiki/Commands-and-Permissions), [API](https://github.com/joshuaprince/CoordinateOffset/wiki/API), and [Implications and Limitations](https://github.com/joshuaprince/CoordinateOffset/wiki/Implications-and-Limitations). Use the [v6 Upgrade Guide](https://github.com/joshuaprince/CoordinateOffset/wiki/v6-Upgrade-Guide) for migration context; pages marked "Outdated v5" are historical. Cross-check version-specific examples against current code. Mention needed wiki updates when handing off behavior changes.
- Read [AgentsUpdating.md](docs/AgentsUpdating.md) for Minecraft porting work and `docs/Testing.md` for gameplay regression cases.
- Read `docs/OffsetChangeSequencePaper.md` before changing join, teleport, respawn, world-change, or offset-swap timing. It documents concurrency and observed protocol sequences; verify assumptions against the code and the versions being changed.
- Consult `git log` and `git show` for the affected code. Past changes explain protocol workarounds, concurrency decisions, configuration migrations, and compatibility fixes.
- Inspect upstream source and git history extensively, especially [PacketEvents](https://github.com/retrooper/packetevents), to understand wrappers, serialization, version checks, and the environment this plugin runs in. Inspect Paper or relevant integration sources as needed. Prefer evidence from the dependency versions in use over assumptions based on current upstream HEAD.
- Use `build.gradle.kts`, module build files, and `gradle/libs.versions.toml` for actual build settings and dependency versions. Some older documentation references version settings in `gradle.properties`; those settings now live in the version catalog. Check `README.md` and the applicable changelog entry for advertised server support.

## Build and validation

Run commands from the repository root using the Gradle wrapper. The Java toolchain is currently **25**, configured in root `build.gradle.kts`; CI uses Java 25 as well.

| Command | Purpose |
| --- | --- |
| `./gradlew build` | Build all modules and run automated tests; this is the CI check. |
| `./gradlew :api:test :core:test` | Run the existing API and core unit tests during development. |
| `./gradlew :paper:buildSnapshot` | Build and copy the plugin to `paper/build/CoordinateOffset-Paper-SNAPSHOT.jar` for local server use. |

The distributable shaded JAR is generated under `paper/build/libs/`. PacketEvents is a required server plugin, installed separately.

- For code changes, run relevant automated tests and the build. If the environment prevents validation, explain the blocker and the commands still needed.
- Add tests only for units with meaningful business logic. Existing JUnit 5 tests cover offset alignment/scaling and configuration backup paths; use these as examples of appropriate scope.
- Do not build major integration test infrastructure. Leave gameplay and protocol integration verification to manual Paper server testing by the maintainer.
- Identify applicable cases from `docs/Testing.md` in the handoff. Compilation and unit tests alone do not establish correct gameplay or absence of coordinate leaks.
- Manual testing uses `verbose: true` and `bypassByPermission: false` so operator permissions do not silently disable offsets. The setup helpers and run configuration support this workflow; creating or launching a server is not part of routine automated validation.
- Documentation-only edits need a content and diff check; a full build is unnecessary unless build behavior is affected.

## Protocol and threading rules

- Outgoing absolute X/Z coordinates subtract the player's offset; incoming client coordinates add it back. Leave Y unchanged. Distinguish absolute positions from relative movement and respect relative flags.
- Use existing `PacketOffsetter` helpers for block, chunk, sound, item, and path coordinate representations. Offsets are chunk-aligned; do not mix block and chunk units or translate the same data twice.
- `FixedOffset` represents an exact offset. `ScalableOffset` applies world scaling and configured rounding when resolved. Preserve their distinct contracts, Nether alignment, and integration-specific requirements such as Distant Horizons offset multiples.
- Add packet translators in `core/.../offsetter/client` or `server` and register them in `OffsetterRegistry`. Plugin payload translators live in `offsetter/plugin` and have their own registry in `OffsetterPluginMessage`. Custom PacketEvents wrappers belong in `offsetter/wrapper` when upstream wrappers are missing or unsuitable.
- Packet interception currently handles PLAY packets. Supporting another protocol state requires reviewing `PacketOffsetAdapter` and when offset data becomes available.
- Bukkit events run on the main server thread; packet hooks run on Netty threads. Their ordering can be nondeterministic. Preserve main-thread requirements for provider context and mutation APIs, and thread-safe access to offset data.
- `OffsetHolder` tracks previous, current, and next offsets. Generating an offset and applying it are separate operations. `PacketOffsetAdapter` swaps on `PLAYER_POSITION_AND_LOOK`, uses the next offset for `RESPAWN`, and waits for initial offset generation for `JOIN_GAME`. Chunk unloads must use the appropriate old offset. Do not simplify this sequencing without verifying the packet flow.
- The initial join wait must not block the main server thread. Immediate offset changes in `PaperOffsetSwapper` also depend on packet order and chunk/entity refreshes.
- Account for coordinate-bearing nested data and plugin messages, not just obvious position packets. World border and debug packet handling have dedicated obfuscation behavior; review it when touching those paths.

## Behavior and integration contracts

- New configurations use persistent per-player random offsets with automatic regeneration disabled, plus an override disabling offsets in `world_the_end`. Sharing an offset with The End can expose it through the exit portal's known origin. Check both fresh and upgraded configurations when changing defaults or migration behavior.
- Provider overrides use the first rule whose supplied filters all match, then fall back to the default provider. World filters use the destination world; contextual permissions can still reflect the world being left. Prefer explicit world filters or separate permission prefixes in examples. Permission-based providers expect one matching offset permission per player.
- Explicit regeneration works even when all `regenerateOn*` options are false. `/offset set` calls the current provider's `onOffsetSetByCommand`; random and zero-at-location providers adopt the value into their persistent store. API `setOffset` does not call that hook and can be superseded by the next provider evaluation. Prefer a custom provider and `regenerateOffset` for sustained API-driven behavior.
- External API consumers should use `compileOnly` and must not shade the API. Custom providers need registration, serialization/deserialization, and configuration selecting them; registration alone does not activate a provider.
- `/offset query` deliberately reveals offsets and real coordinates; retain separate permissions for querying oneself and others. Ordinary command coordinates, including `/tp`, remain in real server coordinate space. Do not assume packet translation also rewrites command arguments.
- Preserve automatic zero offsets for detected Bedrock players. Distant Horizons Support requires offset components divisible by 64; incompatible requests are rejected, and `auto` rounding helps newly generated offsets. Offset changes can invalidate client maps, waypoints, and cached chunks/LODs. These are documented consequences; anticheat compatibility is also limited.
- World border obfuscation intentionally conceals unseen walls and limits moving-border updates; disabling it permits coordinate inference. Collision patches for bamboo, dripstone, and sulfur spikes intentionally remove server-side collision checks to prevent offset-related movement glitches. Understand these tradeoffs before treating them as ordinary gameplay bugs.

## Style, configuration, and releases

- Follow nearby Java and Kotlin DSL style: four-space indentation, existing naming and import conventions, and JSpecify `@NullMarked`/`@Nullable` where appropriate. Document API contracts and non-obvious protocol or concurrency behavior. Avoid unrelated reformatting.
- Configuration and message defaults are defined in Java through ConfigLib. Update the appropriate interfaces, serializers, defaults, and migration logic when changing configuration. Preserve the backup-before-write behavior in `ConfigVersion` and consider persisted provider data when changing provider names or keys.
- Loading configuration rewrites generated YAML and removes user comments and unknown keys. Migration must preserve behavior, not just rename keys: legacy `persistent` and `regenerateOnJoin` have inverted meanings. Check `RegenerateConfig` and persistence adapters alongside the upgrade guide.
- Global configuration keys have been deliberately alphabetized in past changes; follow the surrounding ordering when adding keys.
- Vendored Hurricane code under `paper/.../lib/org/geysermc/hurricane/` records its upstream revision in `README-HURRICANE.md`; preserve attribution and mark local modifications with `// CoordinateOffset` as the existing code does.
- `CHANGELOG.md` is machine-parsed by release automation. When explicitly asked to edit it, preserve `# v...` headings and the `*Supported Minecraft servers: Paper ...*` line format. Follow its instruction against adding hard newlines within entries.
- `.github/workflows/` defines build, Maven Central publishing, and release automation. A push to `ver/*` triggers Maven Central publishing; release tags trigger distribution releases. Treat requested git actions with those effects in mind.
