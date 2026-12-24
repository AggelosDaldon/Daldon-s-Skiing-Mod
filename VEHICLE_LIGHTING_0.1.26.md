# Advanced Light Bulbs — 0.1.26

- Removed the old translucent cone and halo geometry, which could interfere with ice/water rendering.
- Removed the optional Flashier Flashlights mixin, reflection bridge, and configuration. This release has no Flashier dependency or redistributed Flashier assets.
- Both vehicles now use an original full-screen surface-light shader, reading a separate color/depth copy rather than drawing or writing world geometry. Front, roof and rear work lamps are white, reverse lamps white and tail/brake lights red; cabin and beacon retain warm colors.
- Existing server-side temporary invisible block lights are retained and extended in the direction of the headlights. They also work if the shader is unavailable. Lens positions are grounded in the supplied mesh geometry.
- Max 12 nearby shader lights; no screen-space cast-shadow simulation. Central world-ray clipping is approximate. No world or inventory migration.
- Runtime GPU/renderer and shader-pack compatibility must be verified in game.
