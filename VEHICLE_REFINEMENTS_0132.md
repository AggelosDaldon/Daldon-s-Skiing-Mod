# 0.1.32-dev
- Dashboard centered by 2.4 model units, lifted .45, moved toward cabin by 1.2, tilted up 24 degrees and widened to 1.35x. Shared inverse transform for interaction on both vehicles.
- Weather uses the complete native 300x174 forecast area, stretched to the whole 360x190 screen above the navigation strip; no clipped forecast or duplicate header.
- Both roof ladders retain climbable bounds through the top rung, use real solid rungs and gently align an approaching player with the narrow zipper opening. No mount or teleport. Actual open/closed geometry and per-element selection, camper door hinge collision, individual panel buttons.
- Lever clicks for camp switches; positional open/close sounds. Tent cannot collapse with a player climbing.
- Consistent legacy amber beacon geometry and glow on snowmobile, Jeep, pickup and pickup module poles. Base position restored on removal. 
- Snowmobile track interpolation and terrain/steering animation frozen when secured on a carrier.
- Added Forge integration checks for screen ray / ladder top / door state / beacon position. In-game verification still required for camera perspective and walking on uneven terrain.
