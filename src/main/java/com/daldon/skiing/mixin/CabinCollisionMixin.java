package com.daldon.skiing.mixin;
import com.daldon.skiing.CableCabin;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import java.util.*;
@Mixin(Entity.class)
public abstract class CabinCollisionMixin {
 // Entity collision uses the physical platform AABB. On uphill runs it can rise into
 // a client's feet before the corresponding movement packet reaches the server.
 @Inject(method="canCollideWith",at=@At("HEAD"),cancellable=true)
 private void skiing$ascendingDeck(Entity other,CallbackInfoReturnable<Boolean> ci){
  Entity e=(Entity)(Object)this;
  if(e instanceof Player p && other instanceof CableCabin cabin && cabin.movingOccupant(p))ci.setReturnValue(false);
  if(e instanceof LivingEntity&&!e.isPassenger()&&(other instanceof com.daldon.skiing.FrostlineEntity||other instanceof com.daldon.skiing.PickupEntity||other instanceof com.daldon.skiing.VintageEntity))ci.setReturnValue(false);
 }
 @ModifyVariable(method="collide",at=@At("HEAD"),argsOnly=true)
 private Vec3 skiing$walls(Vec3 motion){
 Entity e=(Entity)(Object)this;
 if(!(e instanceof LivingEntity)||e.isPassenger()||motion.lengthSqr()<1e-10)return motion;
 motion=com.daldon.skiing.multimedia.VehicleBodyCollision.move((LivingEntity)e,motion);
 motion=com.daldon.skiing.multimedia.ModuleCollision.move((LivingEntity)e,motion);
 for(CableCabin c:e.level().getEntitiesOfClass(CableCabin.class,e.getBoundingBox().expandTowards(motion).inflate(3.5),x->!x.chair())){
 // Only the local player's interpolated collision frame owns cabin walls in transit.
 if(!e.level().isClientSide&&e instanceof Player p&&c.movingOccupant(p))continue;
 float angle=(c.getYRot()+c.doorSide()*90f)*(float)Math.PI/180;
 Vec3 q=e.position().subtract(c.position()).yRot(angle),d=motion.yRot(angle);
 double r=e.getBbWidth()/2,h=e.getBbHeight();
 AABB a=new AABB(q.x-r,q.y,q.z-r,q.x+r,q.y+h,q.z+r);
 List<VoxelShape> walls=new ArrayList<>();
 // A virtual deck supports downward walking while the rising real deck is ignored.
 if(e instanceof Player p && c.movingOccupant(p) && q.y>=.269)
  walls.add(Shapes.box(-1.25,0,-1.25,1.25,.27,1.25));
 walls.add(Shapes.box(-1.25,2.409,-1.25,1.25,2.62,1.25));
 walls.add(Shapes.box(-1.25,.25,-1.25,-1.10,2.409,1.25));
 walls.add(Shapes.box(1.10,.25,-1.25,1.25,2.409,1.25));
 walls.add(Shapes.box(-1.10,.25,1.10,1.10,2.409,1.25));
 walls.add(Shapes.box(-1.10,.25,-1.25,c.canExit()?-.72:1.10,2.409,-1.10));
 if(c.canExit())walls.add(Shapes.box(.72,.25,-1.25,1.10,2.409,-1.10));
 double y=Shapes.collide(Direction.Axis.Y,a,walls,d.y);a=a.move(0,y,0);
 double x=Shapes.collide(Direction.Axis.X,a,walls,d.x);a=a.move(x,0,0);
 double z=Shapes.collide(Direction.Axis.Z,a,walls,d.z);
 motion=com.daldon.skiing.multimedia.VehicleBodyCollision.resolved(motion,d,new Vec3(x,y,z),-angle);
 }
 return motion;
 }
}
