# NORDCREST expedition development checkpoint
Base: Daldon's Skiing Mod 0.1.28, Forge 1.20.1. Draft version 0.1.29-dev.
No Gradle build, compilation, Minecraft launch or repository push was performed.

## Implemented source
- Imported the supplied NORDCREST mesh geometry, UV atlases, dye palettes, decals, emissive textures, model pivots and interaction positions for both roof tents, electronics, snowmobile carrier and pickup camper.
- Server-owned multimedia screen/menu, passenger editing, per-vehicle page and color settings, CD metadata, manual GPS routes (up to 12 saved routes / 256 points each), route advancement and dashed return-to-route line.
- Optional weather antenna, native Winter Season forecast layout adapter, rear-camera attachment and automatic reverse page.
- Separate module inventories, hatches, doors, ladders, storage/crafting/terminal interactions, upright walking anchor and carrier ramp support/actual entity mounting; preserve prior vehicle audio/respray/lighting.
- Vendor tooltips and optional accessory items; provisional costs and capacities in source. Camper requires empty bed AND roof cargo, disconnected trailer; roof tent requires removal of roofing bars. Deployed tent prevents driving. Carrier must be lowered and stopped to load/unload.
- Self-contained source and generated resources; importer can regenerate meshes from the supplied model ZIP and included base pickup geometry.

## Outstanding / deliberately not asserted
- No build or gameplay tests. In particular movement, mount, collision, picking, render alignment, networking and shaders need in-game verification.
- Dashboard framebuffer and real reverse camera world rendering are NOT activated. Camera page reports feed unavailable until a renderer is provided. Model anchors are imported, with separate attachment flags.
- Optional JourneyMap API v2 integration is in compat/journeymap-v2. Supply matching API jar with -PjourneyMapApiJar=... when building. Xaero and other map providers need verified adapters. GPS reports no signal when a provider is absent; no invented map tiles.
- Daldon's Storage 0.7.0 companion bridge and patch are in compat/storage-0.7.0; this must be applied and built in that mod before real remote terminal linkage is available. The original Storage security must remain authoritative.
- Tent folding and ramp transitions use exported discrete states; additional animation tuning, full bed/sleep logic, ski display rack and camper light illumination/heat simulation remain future tasks. The standing anchor is a first implementation, not a fully simulated interior collision system.
- New prices, inventory sizes, and camper requirements are provisional.

