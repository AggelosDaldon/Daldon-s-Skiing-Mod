package com.daldon.skiing.client.multimedia;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
/** Camera-render provider boundary. Later model mounts supply precise origin; the world renderer
 * must be guarded for Oculus/shaders, never called recursively from GUI or vehicle render. */
public final class ReverseCameraFeed {
 public interface Renderer {ResourceLocation latest(Entity vehicle);}
 private static Renderer renderer;
 public static void register(Renderer r){renderer=r;}
 public static ResourceLocation texture(Entity e){return renderer==null?null:renderer.latest(e);}
 private ReverseCameraFeed(){}
}
