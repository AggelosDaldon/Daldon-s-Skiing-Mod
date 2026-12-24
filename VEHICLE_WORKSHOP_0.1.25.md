# Vehicle workshop — additional 0.1.25 source changes

This is layered on the unbuilt 0.1.25 vehicle audio update.

## Vehicle vendor
- Vehicle Respray Kit: 5 diamonds. One kit consumed only after a changed color is applied (creative players do not consume it).
- Mechanics Kit: 3 diamonds, reusable.
- Advanced Light Bulbs: 8 diamonds per set. One installed set per car.
- Prices for Mechanics Kit and bulbs are provisional. All three are available from the Vehicle vendor and creative tab, not added as crafting recipes.

## Respray
Stand beside a stopped Expedition Pickup or Nordic Rover, right-click with the kit.
The server-validated GUI previews original paint or any of the 16 dye colors. Apply changes only the base paint. Existing decals/liveries, seat colors, upgrades, cargo and attachments are not touched. Cancel has no cost.

## Mechanics
Stand beside a stopped car and right-click with the reusable kit. The simple inventory has three real upgrade slots. The first implemented upgrade type is Advanced Light Bulbs, allowed in any one slot; duplicates are rejected. Normal inventory clicks and shift-clicks work. Removing the bulbs removes enhanced lighting. The actual slot contents are saved in the vehicle NBT, synchronized to clients for rendering, and returned as separate items when packing or destroying a vehicle with drops enabled.

## Advanced lighting
The rig follows the actual lens locations and chassis pitch/roll/yaw: front headlights, roof lamps, Rover rear floodlight, reverse lamps, tail/brake lights, cabin lamp and rotating amber beacon. Vanilla light nodes are distance-limited and raycast-clipped, cached per car, and removed when no longer needed. No terrain blocks are replaced. Client-only original colored cone/halo rendering is bounded by camera distance and number of beams.
Flashier Flashlights 1.2.0, if installed client-side, is optionally integrated through its public ActiveFlashlight constructor and a guarded frame-light map hook. White directional lamps can use its existing renderer's shadow and bloom paths within its light/shadow budget. No code, shaders, textures or other assets from that JAR are redistributed. Red/amber and lights above renderer capacity use the independent fallback. Without Flashier installed, the enhanced block lighting and independent light cones/halos still work, but are not true shader-space shadows, colored terrain lights or post-process bloom.

## Small fix
Horn cockpit part ID moved to 46, avoiding the equipment-part ID 40 collision introduced by the prior audio work.

## Pending
No Gradle build, compile or in-game run was done. Verify both menus, survival price and consume/cancel behavior, save/reload, pickup and destruction, multiplayer, lighting cleanup, optional mod present/absent, and shader/Embeddium compatibility in the next build. Network version is 20. Both sides must use the same release.
