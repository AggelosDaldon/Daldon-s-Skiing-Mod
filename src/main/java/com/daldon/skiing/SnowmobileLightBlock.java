package com.daldon.skiing;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
/** Temporary non-item light that expires on its own and never replaces terrain. */
public final class SnowmobileLightBlock extends Block {
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty LEVEL=net.minecraft.world.level.block.state.properties.IntegerProperty.create("level",0,15);
    public SnowmobileLightBlock(){super(Properties.of().noCollission().noOcclusion().replaceable().strength(-1,3600000).noLootTable().lightLevel(s->s.getValue(LEVEL)));registerDefaultState(stateDefinition.any().setValue(LEVEL,15));}
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> b){b.add(LEVEL);}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.INVISIBLE;}
    @Override public VoxelShape getShape(BlockState state,BlockGetter world,BlockPos pos,CollisionContext ctx){return Shapes.empty();}
    @Override public void onPlace(BlockState state,Level level,BlockPos pos,BlockState old,boolean moving){
        if(!level.isClientSide)level.scheduleTick(pos,this,6);
    }
    @Override public void tick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random){
        int desired=0;
        if(!level.getEntitiesOfClass(SnowmobileEntity.class,new AABB(pos).inflate(14),e->e.headlightActive()&&e.headlightPositions().contains(pos)).isEmpty())desired=15;
        if(desired<15)for(var e:level.getEntitiesOfClass(FrostlineEntity.class,new AABB(pos).inflate(17),FrostlineEntity::anyLights))desired=Math.max(desired,e.lightLevelAt(pos));
        if(desired<15)for(var e:level.getEntitiesOfClass(PickupEntity.class,new AABB(pos).inflate(17),PickupEntity::anyLights))desired=Math.max(desired,e.lightLevelAt(pos));
        if(desired<15)for(var e:level.getEntitiesOfClass(VintageEntity.class,new AABB(pos).inflate(17),VintageEntity::anyLights))desired=Math.max(desired,e.lightLevelAt(pos));
        if(desired<15&&!level.getEntitiesOfClass(CableCabin.class,new AABB(pos).inflate(4),e->!e.chair()&&e.lightPositions().contains(pos)).isEmpty())desired=15;
        if(desired==0)level.removeBlock(pos,false);
        else{if(state.getValue(LEVEL)!=desired)level.setBlock(pos,state.setValue(LEVEL,desired),Block.UPDATE_ALL);level.scheduleTick(pos,this,6);}
    }
}


