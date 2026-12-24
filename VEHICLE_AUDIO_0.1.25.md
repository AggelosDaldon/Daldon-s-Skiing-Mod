# Vehicle audio update (0.1.25) — source checkpoint, not a build

Based on the full local 0.1.24 source. Applies to Expedition Pickup and Nordic Rover only.

- Ignition plays a new isolated starter/engine catch effect; forward and reverse propulsion become available after a 48-tick (2.4 s at 20 TPS) crank period.
- The server sends a gear-shift sound only on real forward/reverse motion after a change of direction or a sustained stop. No repeated key-held gear clicks.
- The continuous engine loop changes pitch and level with real speed and acceleration. An added forward-launch sound follows the shift.
- Supplied idle, gear shift, reverse, snow tire, interior driving and falling snow audio clips are edited to OGG Vorbis. Exterior loops are mono for positional audio, interior-only loops use stereo; loop boundaries are crossfaded and peak levels checked.
- The new starter, loaded running, acceleration and horn recordings are generated sound effects. The previous pickup sound event names remain registered, but Automobility's engine sound is no longer selected.
- Right-click the small red button on the existing steering wheel from the driver seat to sound the horn; the server verifies the existing cockpit ray pick and driver permission.
- Snow-road audio uses the physics snow classification, including the optional seasonal snow blocks. Falling snow in the cabin supports vanilla snowfall plus Daldon's Winter Season 0.3.42's client weather enum (early/light/normal snow and all blizzards). It respects overhead shelter.
- First-person motor and tire audio is reduced; cabin driving and snowfall audio is private to the first-person occupant.
- Network version 19; server and clients should use the same release when eventually built.

No Gradle build, compilation, or Minecraft runtime test has been performed. All resource paths and sound-registration references have been inspected; the new OGG files were successfully decoded. The independent gear-state test in tools/VehicleAudioStateTest.java is ready to run with the next build.

## Runtime checks for the next build
1. Ignition on/off, idle, held W during ignition, W after ignition, stop and start.
2. S braking from forward motion, reversing, then W to forward without repeated shifts.
3. First-person vs third-person and outside networked listener volume.
4. Snow layer, seasonal snow, clear ground, indoor roof, custom snowfall and blizzards.
5. Driver horn ray pick for each model, including steering while driving; passengers/outside players cannot trigger it.
6. Exit, reconnect, leave tracking range, and sound resource reload; check that no stale loops remain.
