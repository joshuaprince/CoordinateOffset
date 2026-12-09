Updating
========

A Minecraft port adds support for the target version while preserving coordinate obfuscation and normal gameplay.
Plan to keep older supported servers working, and agree on any change to the support range with the maintainer.
Follow [AGENTS.md](../AGENTS.md) for the maintainer's approval and release workflow.

## Establish the versions

- Read the support range in the [README](../README.md) and the most recent applicable [changelog entry](../CHANGELOG.md).
  Check earlier ports in Git history for version-specific workarounds and support decisions.
- Identify the exact Paper build and PacketEvents release or development build to use. Check the PacketEvents source
  at the corresponding tag or commit, and confirm that the installable Spigot plugin contains any required fix. If the
  requested release has a port blocker, explain the evidence and discuss the dependency choice with the maintainer.
  Continue reviewing the protocol while an upstream fix or build is pending.
- Identify the pins that need changing in [the version catalog](../gradle/libs.versions.toml). `paper-api` selects the
  Paper API and paperweight development bundle. `paper-apiversion` sets the minimum version in `paper-plugin.yml`.
  Compile against the existing minimum where possible. If the target needs a new Paper API or internal hook, check the
  impact on older servers before changing either setting. Check the README's requirements and the local
  [run configuration](../.run) against the versions selected for the port.

## Review the changelog and the wire format

1. Read Mojang's release notes, including the technical changes and bug fixes. Follow features that can involve
   position, such as movement, block shapes, effects, debug views, and text containing coordinates. Use the notes to
   identify code to inspect and gameplay to test. For example, `/fillbiome` gaining block accuracy in 26.4 pointed to a
   change in biome storage that also affected regular chunk packets.
2. Compare the packet registrations in both directions and across protocol states. Use the exact server JARs from
   [Mojang's version manifest](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json) and the
   [PacketEvents source](https://github.com/retrooper/packetevents) for the old and target versions. Read the Minecraft
   and protocol versions from `version.json`. For bundled server JARs, extract the inner server JAR from
   `META-INF/versions/`. Compare the `*Protocols` classes and the codecs for packets that were added or changed. Also
   check which existing packet types the new features use.
3. Follow nested codecs even when the packet class or its PacketEvents wrapper is unchanged. Examine how chunks,
   palettes, position paths, particles, block entity data, item components, and plugin payloads are read and written.
   Compare the vanilla format with PacketEvents' version gates, optional fields, flags, array lengths, and registry
   lookups. Record what is an absolute position, what is relative, and which unit each field uses. Preserve unrelated
   fields when rebuilding an object. For example, 26.4 added `startImmediately` to stepped movement paths, and the
   path translator needed to preserve it even though the coordinates were already handled.
4. Check each coordinate-bearing path against the [offsetter registry](../core/src/main/java/com/jtprince/coordinateoffset/offsetter/OffsetterRegistry.java)
   and the relevant translator or Paper hook. Follow the server call site when the meaning of a field is unclear.
   Trace coordinates in text to their message key and arguments. For example, the spawn-protection action bar embeds
   a block position as text in a system chat packet. Ordinary command arguments use real server coordinates.
5. For position-dependent gameplay, check the actual block or entity settings and inherited code. A new block can
   inherit a shape modified by a collision patch even when its vanilla shape has zero positional offset. Icicles in
   26.4 share the `SpeleothemBlock` shapes that CoordinateOffset patches for dripstone and sulfur spikes.

Name the extracted JARs `vanilla-old.jar` and `vanilla-new.jar` to run this example diff of PLAY registrations.

```sh
javap -p -c -classpath vanilla-old.jar net.minecraft.network.protocol.game.GameProtocols > old-protocol.txt
javap -p -c -classpath vanilla-new.jar net.minecraft.network.protocol.game.GameProtocols > new-protocol.txt
diff -u old-protocol.txt new-protocol.txt
```

Use the same approach for packet classes and the types their codecs reference. Constant-pool indices can change
between builds, so focus on the resolved references and instructions when reviewing the diff. The
[Minecraft Wiki protocol reference](https://minecraft.wiki/w/Java_Edition_protocol) and
[Prismarine protocol docs](https://prismarinejs.github.io/minecraft-data/protocol/) can help locate relevant packets.
Check their version coverage against the JARs in use.

## Make the required changes

- After approval for substantive changes, update the selected version pins, README requirements, and local run
  configuration as applicable.
- Place outgoing and incoming translators in `offsetter/server` and `offsetter/client`, respectively, and register
  them in `OffsetterRegistry`. Use the existing `PacketOffsetter` helpers for the relevant coordinate units. Custom
  PacketEvents wrappers live in `offsetter/wrapper`. Prefer an upstream fix for a codec shared across plugins.
- Review `PacketOffsetAdapter` before extending beyond PLAY, since an offset may be unavailable in an earlier phase.
  Read [OffsetChangeSequencePaper.md](OffsetChangeSequencePaper.md) before changing join, teleport, respawn, or offset
  swap timing. World border and debug packets have dedicated behavior on Paper.
- For Distant Horizons payloads, consult the [protocol reference](DistantHorizons.md) for the compatible client and
  server plugin versions and message IDs. Distant Horizons compatibility can follow the Minecraft port when the
  integration has yet to be updated.

## Validate and hand off

Run the build and create the local test JAR in separate Gradle invocations from the repository root. Combining the
tasks can trigger Gradle's implicit dependency check because their outputs overlap.

```sh
./gradlew build
./gradlew :paper:buildSnapshot
```

If the normal build targets an older Paper version, a throwaway checkout with the target development bundle can check
the Paper API and internal calls against the new version. Record which bundle each check used. For a suspected codec
regression, a small offline test can serialize representative data with Minecraft, decode and re-encode it with the
exact PacketEvents build, then check that Minecraft reads it back. In 26.4, PacketEvents 2.15.0 truncated mixed-biome
palettes and caused clients to disconnect. A single-biome palette passed because it had no packed entries to truncate.
The [upstream biome palette fix](https://github.com/retrooper/packetevents/commit/5c462d689eb60d81c8ed3a055e9875701de80ae9)
passed the same offline round trip.

Use [Testing.md](Testing.md) for the maintainer's in-game pass. The [setup script](../scripts/setup_server.sh) and
IntelliJ run configuration support a local `run-<version>` server. The script's optional PacketEvents argument
downloads a release. For a development build, install the matching Spigot JAR alongside the CoordinateOffset snapshot
in `run-<version>/plugins/`. Use `verbose: true` and `bypassByPermission: false`, verify the client has a nonzero offset,
and check both the target version and a previously supported version. Start with joining and loading chunks, then
cover offset changes and the affected features from the changelog. Verify that F3 shows shifted coordinates, and
inspect the relevant packets or messages for leaks that F3 would miss.

For a network disconnect, match the timestamp in `run-<version>/logs/latest.log` to the client's
`debug/disconnect-*-client.txt`. Use the report's failing packet and stack trace to identify the codec, then confirm
which Paper and PacketEvents builds the server loaded. `-Dcoordinateoffset.debug=true` enables the packet sequencer
when packet ordering matters.

In the handoff, record the dependency versions, the compatibility decisions, the automated results, and the specific
in-game cases still to run. Mark gameplay verification as pending when only builds, source review, or offline codec
checks have run. Call out unrelated leaks or regressions as follow-up findings. Follow the release workflow in
[AGENTS.md](../AGENTS.md) for changelog entries and publication.
