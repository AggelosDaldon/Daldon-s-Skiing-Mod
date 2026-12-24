# Advanced Light Bulbs and transmission audio — 0.1.27
- Added depth-clipped volumetric scattering on sky and terrain with a soft optical lens halo, stronger textured surface illumination, longer forward and roof light range and increased tracking/view distance.
- Original soft camera-facing haze ribbons provide a second visible beam path even if a renderer cannot run the surface shader. Additive color-only writes, depth testing enabled, no world depth writes, no opaque geometry.
- Increased real temporary vanilla light coverage, retaining a bounded budget. Headlights project 30 blocks and roof lights 33 in client shader. No Flashier dependency.
- Gear cues latch until ignition shutdown, with two matching motion ticks before changing direction; repeated stops, blocked wheels, and held throttle cannot replay the same gear cue. A confirmed direction reversal and return to forward each play once.
- No shader-pack or Minecraft runtime test yet; the screen-space scattering and shadows are approximate.
