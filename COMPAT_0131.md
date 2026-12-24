# 0.1.31-dev
- Textured parking view driven by bounded progressive ray casting; block texture, biome tint and small nearby entity silhouettes. No second world render.
- Optional native Xaero loaded map texture adapter and JourneyMap 1.9/2.x APIs; no API classes bundled. Map cache refresh and center-first requests.
- Shared vehicle GPS viewport, route save acknowledgement, revision guard on destructive route operations.
- Camper passenger walking translated in vehicle-relative coordinates on both sides; no mount needed; block collision guard.
- Cabin lights do not place exterior light blocks; preserve local lit model faces and exterior lamps.
- Optional Etched local sound records, vanilla/modded record items; no remote audio downloading.
- Dashboard framebuffer restores actual prior GL state, bounded screen cache.
- Runtime verification with user’s exact modpack (shader, optional APIs, multiplayer walking) still required.
