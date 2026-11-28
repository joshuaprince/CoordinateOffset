Distant Horizons Protocol Reference
==================================

_Last updated: 2026-11-27_

This document records Distant Horizons (DH) and DHSupport (DHS) protocol history relevant to
[PluginOffsetterDistantHorizons](../core/src/main/java/com/jtprince/coordinateoffset/offsetter/plugin/PluginOffsetterDistantHorizons.java).
The reference covers protocols through 16; DH and DH-core source links target release 3.3.4.

Protocol Compatibility Rules
----------------------------

**Each DH and DHS build supports exactly one DH network protocol version. Both ends must use the same
protocol version and plugin channel. Neither negotiates a supported range or falls back to another protocol.**

* DH declares [`ModInfo.PROTOCOL_VERSION`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/blob/3.3.4/api/src/main/java/com/seibel/distanthorizons/coreapi/ModInfo.java#L34). Its [`AbstractPluginPacketSender.decodeMessage`](https://gitlab.com/distant-horizons-team/distant-horizons/-/blob/3.3.4/common/src/main/java/com/seibel/distanthorizons/common/AbstractPluginPacketSender.java#L85) compares the incoming
  version with that constant and returns an [`IncompatibleMessageInternalEvent`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/blob/3.3.4/core/src/main/java/com/seibel/distanthorizons/core/network/event/internal/IncompatibleMessageInternalEvent.java#L6) on any mismatch, before decoding the
  message type or body. Outgoing messages use the same constant.
* DHS declares [`PluginMessageHandler.protocolVersion`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/blob/develop/src/main/java/no/jckf/dhsupport/core/handler/PluginMessageHandler.java#L43). Its [`readPluginMessage`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/blob/develop/src/main/java/no/jckf/dhsupport/core/handler/PluginMessageHandler.java#L123) rejects any unequal version before
  decoding the message type or body, responding with a [`CloseReasonMessage`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/blob/develop/src/main/java/no/jckf/dhsupport/core/message/plugin/CloseReasonMessage.java#L24). Outgoing messages use its own constant.
* DH's [`closestProtocolVersion`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/blob/3.3.4/core/src/main/java/com/seibel/distanthorizons/core/multiplayer/client/ClientNetworkState.java#L73) tracks mismatches for diagnostics; it does not select a compatible codec.
* [Forge's special handling of the protocol header](https://gitlab.com/distant-horizons-team/distant-horizons/-/blob/3.3.4/common/src/main/java/com/seibel/distanthorizons/common/AbstractPluginPacketSender.java#L50) accommodates mod-loader framing, not another protocol version.

These checks were confirmed in the inspected DH release tags from 2.3.3-b through 3.3.4, DHS tags 0.10.0 through
0.14.0, and the protocol-16 DHS development revision linked below. The exact-match check is also present when DH's shared packet sender
was introduced in [September 2024](https://gitlab.com/distant-horizons-team/distant-horizons/-/commit/23ac6ec957f34d10ded63a3089769673666ea98d). This describes the inspected implementation and
history, rather than a guarantee about future upstream releases or third-party forks.

The implementation evidence is pinned here:

* [DH packet sender and version check](https://gitlab.com/distant-horizons-team/distant-horizons/-/blob/3.3.4/common/src/main/java/com/seibel/distanthorizons/common/AbstractPluginPacketSender.java)
* [DH protocol constant](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/blob/3.3.4/api/src/main/java/com/seibel/distanthorizons/coreapi/ModInfo.java)
* [DH mismatch diagnostics](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/blob/3.3.4/core/src/main/java/com/seibel/distanthorizons/core/multiplayer/client/ClientNetworkState.java)
* [DHS packet handler, version check, and outgoing header](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/blob/a2e71c1e9d5ed75f1551e2e1b4787efa80bea844/src/main/java/no/jckf/dhsupport/core/handler/PluginMessageHandler.java)

CoordinateOffset supports several protocols by recognizing and modifying each protocol's coordinate-bearing fields.
It preserves the DH protocol number; it does not convert a message from one DH protocol into another. For example,
DH protocol 16 cannot communicate with DHS protocol 15 just because CoordinateOffset understands either layout.
Different DH and DHS release numbers can interoperate when their protocol, channel, and payload contracts match.

Version Reference
-----------------

| DH protocol | Distant Horizons client | DHSupport plugin | Relevant Minecraft versions | CoordinateOffset support |
| --- | --- | --- | --- | --- |
| <= 10* | Before 2.3.3 | Before 0.10.0 | — | Unsupported |
| 11* | 2.3.3–2.3.6 | 0.10.0–0.11.0 | 1.21.4–1.21.10 | Since 6.1.0 |
| 12* | No release | No release | — | Since 6.1.0 |
| 13* | 2.4.0–2.4.5 | 0.12.0 | 1.21.4–1.21.11 | Since 6.1.0 |
| 13 | 3.0.0–3.0.3 | 0.13.0–0.13.1 | 1.21.4–1.21.11; 26.1.x | Since 6.1.5 |
| 14 | No release | No release | — | Since 6.1.7 |
| 15 | 3.1.0–3.2.0 | 0.14.0 | 1.21.4–1.21.11; 26.1.x–26.2 | Since 6.1.7 |
| 16 | 3.3.0–3.3.4 | No release | 1.21.4–1.21.11; 26.1.x–26.3 | Since 6.2.1 |

\* Protocol versions marked with an asterisk use the "old" plugin channel name, `distant_horizons:message`. In DH 3.0.0, the plugin channel was renamed to `distant_horizons:msg`. Note that this did not come with a version number bump; protocol 13 could refer to either channel (but the client and plugin must still match for proper operation).

DH beta suffixes (`-b` in version metadata, `b` in git tags) are omitted from release ranges for readability.

CoordinateOffset's minimum integration version must also support the server's Minecraft version. The corresponding
Paper ranges are listed below; see [CHANGELOG.md](../CHANGELOG.md) for release details.

| CoordinateOffset releases | Supported Paper versions |
| --- | --- |
| 6.1.0, 6.1.1, 6.1.2 | 1.21.4–1.21.11 |
| 6.1.4–6.1.5 | 1.21.4–26.1.2 |
| 6.1.6–6.1.7 | 1.21.4–26.2 |
| 6.2.0–6.2.1 | 26.1.2–26.3 |

Protocol Change History
-----------------------

### Protocol 11: initial supported coordinate layout

DHS [`9a90ee4`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/9a90ee4378407986235acdf5944e81dd68e0fb34) (2025-06-30) removed border-center scaling and moved from protocol 10 to 11.
[`10450a8`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/10450a8) (2025-07-03) then changed header handling to match DH's collapsing of Forge's packet ID
into the protocol-version field. CoordinateOffset's initial integration uses a short protocol number followed by a
short message type, and declares protocol 11 as its minimum.

CoordinateOffset [`cdd4d28`](https://github.com/joshuaprince/CoordinateOffset/commit/cdd4d28aebee0e31a9d9b70c90891b1b44992e11) (2025-12-13), released in 6.1.0, added LOD section-position translation,
beacon X/Z translation, configuration-border handling, and rejection of requests whose offsets cannot align to the
requested section size. It declared support for protocols 11–13 on `distant_horizons:message`.

### Protocol 12: separate server and level identities

DH core [`034ec7d65`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/commit/034ec7d656aa2ac9a1d5c00798b506046d11b179) (2025-08-16) raised the protocol to 12. DHS
[`6532418`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/6532418b5beeaf9f6aad9775eb415527f10fa46c) (2025-10-19) adopted it while splitting the level-init key into [`serverKey`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/blob/develop/src/main/java/no/jckf/dhsupport/core/message/plugin/LevelInitMessage.java#L35) and [`levelKey`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/blob/develop/src/main/java/no/jckf/dhsupport/core/message/plugin/LevelInitMessage.java#L37).
These are identity fields, not coordinates. The CoordinateOffset integration does not rewrite them.

No inspected released DH or DHS tag uses protocol 12. In particular, the protocol-12 development revision identifies
itself as 2.3.5-b-dev, but the inspected **released** 2.3.5-b tag uses protocol 11. A development version name must not
be used to infer the protocol of its eventual release.

### Protocol 13: adjacent LOD data, then a channel rename

DH core [`a6ddc561a`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/commit/a6ddc561a0089f7350735b0ef3289abc18ac4936) (2025-11-15) raised the protocol to 13. DHS
[`79cc6e3`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/79cc6e3218750611d668063850ab8b9f5e538ab0) (2025-11-27) added four adjacent-data lengths to its serialized LOD data. The packed
section position remained at the beginning, so CoordinateOffset could continue translating it without decoding or
recompressing the remainder. DHS 0.12.0 is the corresponding release for DH 2.4.x.

DH later shortened its channel while retaining protocol 13. DHS [`a189487`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/a189487) (2026-04-19) adopted
`distant_horizons:msg` for DHS 0.13.0/DH 3.0 compatibility. CoordinateOffset
[`e024076`](https://github.com/joshuaprince/CoordinateOffset/commit/e02407658408869d9affcb540ea114adb5c497dc) (2026-05-24), released in 6.1.5, registered both channel names. This was a channel
compatibility change, not a protocol-number increase.

### Protocol 14: level-init requests shift message IDs

DH core [`f69ad051d`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/commit/f69ad051d) (2026-06-01) introduced protocol 14 in 3.0.4-b-dev during the immersive-portals integration.
DHS [`fb8f98c`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/fb8f98c52f19a6d9634d3ce991e647b8622a1319) (2026-06-02) registered [`LevelInitRequestMessage`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/blob/develop/src/main/java/no/jckf/dhsupport/core/message/plugin/LevelInitRequestMessage.java#L23) at ID 3. This shifted the IDs of
configuration and subsequent messages by one. DHS's commit describes the upstream protocol as currently broken;
neither inspected project has a release tag using it.

CoordinateOffset [`96cf518`](https://github.com/joshuaprince/CoordinateOffset/commit/96cf518632bad80f21680800f3fbe685ae66c62e) (2026-07-05), released in 6.1.7, added the following version-dependent IDs
and raised its maximum declared protocol to 15:

| DH protocol | Configuration | Exception | LOD request | LOD response | Partial update | LOD fragment |
| --- | --- | --- | --- | --- | --- | --- |
| 11–13 | 3 | 5 | 6 | 7 | 8 | 9 |
| 14–16 in the inspected sources | 4 | 6 | 7 | 8 | 9 | 10 |

CoordinateOffset 6.1.7 added the second row's IDs for protocols 14–15. Version 6.2.1 uses those same IDs for protocol 16.

### Protocol 15: original dimension in level initialization

DH core [`4e99594a3`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/commit/4e99594a3) and DHS [`da893ec`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/da893ec1f00904e35e6bf2efb89306bca65afdc5) (2026-06-07) prepended the original dimension's
resource location to the level-init payload. Its layout became dimension resource location, server key, level key,
and server time. No coordinate translation is needed for those fields.

Released DH 3.1.0–3.2.0 and DHS 0.14.0 use this protocol. CoordinateOffset 6.1.7's changelog calls its target
"DHS 0.15 dev build"; the tagged DHS **0.14.0** release is the released protocol-15 mapping. The later
0.15.0-SNAPSHOT line spans both protocols 15 and 16.

DHS [`744af7c`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/744af7c1d3e1b360f7413b2c370b1797ba696adb) (2026-07-12) also added cross-world LOD requests without a protocol increase. This
matters to offset selection: a request's level can differ from the player's current world. The current offsetter
skips the level string and uses the supplied current offset. Cross-world requests and replies arriving after an
offset change need separate lifecycle verification; a protocol-number match does not establish their correctness.

### Protocol 16: regeneration flag and generator plans

DH core [`2ba50a21e`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/commit/2ba50a21e51d13efa4349959c5ede75cdd5a1356) (2026-09-09) raised the protocol to 16 in 3.2.1-b-dev and added a [`regenerate`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/blob/3.3.4/core/src/main/java/com/seibel/distanthorizons/core/sql/dto/FullDataSourceV2DTO.java#L775) boolean later in
the serialized LOD data. During subsequent development, the leading configuration boolean was replaced by a
one-byte generator-plan enum. DHS [`61ed6de`](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/commit/61ed6de27d79cc8fb48f1ebf4118eef5dcc31bd4) (2026-10-05) adopted both changes in 0.15.0-SNAPSHOT.

[Generator-plan ordinals](https://gitlab.com/distant-horizons-team/distant-horizons-server-plugin/-/blob/develop/src/main/java/no/jckf/dhsupport/core/enums/GeneratorPlan.java#L26) are `0 = SURFACE_THEN_CHUNKS`, `1 = SURFACE_ONLY`, `2 = CHUNKS_ONLY`, and `3 = DISABLED`.
CoordinateOffset releases through 6.2.0 read this byte as a boolean for logging. This consumes the correct byte count and
preserves the original byte, but reports plan 0 as disabled and plan 3 as enabled.

CoordinateOffset 6.2.1 adds protocol 16 support and decodes the leading configuration byte according to the protocol in
both directions: a boolean for 11–15, or a generator-plan ordinal for 16. The helper returns a boxed `Boolean` or `Byte`
so `generationSetting=%s` logs `true`/`false` for older protocols and the raw signed byte for protocol 16 and later.
The original byte is preserved so the selected generation plan reaches the other endpoint unchanged.

The message IDs, section-position location in the first LOD fragment, and beacon X/Y/Z/color layout are unchanged.
The offsetter reuses the existing coordinate translation and passes the remaining serialized LOD data, including the
regeneration flag, through unchanged. No API, configuration, stored-offset, or Minecraft support changes are required.

Maintenance and Validation
--------------------------

Unsupported outgoing protocol numbers produce a warning but processing continues using the assumed layout.

When updating this reference or the offsetter:

* Read protocol constants and payload serializers at the exact tags or commits being supported. Check DH's
  [`coreSubProjects`](https://gitlab.com/distant-horizons-team/distant-horizons/-/blob/3.3.4/.gitmodules#L1) gitlink so client source and core source refer to the same build.
* Check channel changes, message registry ordering, nested coordinate fields, and world/offset timing even when
  the protocol number is unchanged. DH's protocol constant explicitly permits exceptions to version bumps.
* Preserve the 64-block offset alignment requirement for DHS's detail-level-6 sections. Generated rounding does not
  guarantee that stored or API-supplied offsets meet it.
* Verify bounds units independently: inspected DHS emits border values obtained in blocks, while DH 3.3.4's
  [`SessionConfig`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/blob/3.3.4/core/src/main/java/com/seibel/distanthorizons/core/multiplayer/config/SessionConfig.java#L19)/[`WorldGenUtil`](https://gitlab.com/distant-horizons-team/distant-horizons-core/-/blob/3.3.4/core/src/main/java/com/seibel/distanthorizons/core/util/WorldGenUtil.java#L16) treats the corresponding generation bounds as chunks. This is an upstream discrepancy
  to resolve separately, not evidence for changing all offset arithmetic by a factor of 16.
* Run the [Distant Horizons gameplay cases](Testing.md#distant-horizons-tests), including fresh client caches,
  beacon updates, incompatible offsets, world transitions, and offset changes while LOD transfers are in flight.
  Compilation and unit tests cannot establish the absence of coordinate leaks.

Offset changes can invalidate cached client LODs. The existing alignment and cache limitations are documented in
the [Implications and Limitations wiki](https://github.com/joshuaprince/CoordinateOffset/wiki/Implications-and-Limitations#partially-compatible-plugins).
