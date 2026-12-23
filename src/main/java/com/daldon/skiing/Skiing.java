package com.daldon.skiing;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(Skiing.ID)
public final class Skiing {
 public static final String ID="daldonsskiing";
 public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,ID);
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,ID);
 public static final DeferredRegister<EntityType<?>> VEHICLES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,ID);
 public static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,ID);
 public static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(ForgeRegistries.MENU_TYPES,ID);
 public static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,ID);
 public static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,ID);
 public static final RegistryObject<EntityType<SnowmobileEntity>> SNOWMOBILE_ENTITY=VEHICLES.register("snowmobile",()->EntityType.Builder.<SnowmobileEntity>of(SnowmobileEntity::new,MobCategory.MISC).sized(1.75F,1.65F).clientTrackingRange(10).updateInterval(1).build(ID+":snowmobile"));
 public static final RegistryObject<EntityType<PickupEntity>> PICKUP_ENTITY=VEHICLES.register("expedition_pickup",()->EntityType.Builder.<PickupEntity>of(PickupEntity::new,MobCategory.MISC).sized(2.40F,2.18F).clientTrackingRange(12).updateInterval(1).build(ID+":expedition_pickup"));
 public static final RegistryObject<Item> PICKUP=ITEMS.register("expedition_pickup",()->new PickupItem(-1));
 public static final Map<DyeColor,RegistryObject<Item>> PICKUP_COLORS=new EnumMap<>(DyeColor.class);
 public static final RegistryObject<MenuType<PickupMenu>> PICKUP_MENU=MENUS.register("expedition_pickup_cargo",()->IForgeMenuType.create(PickupMenu::new));
 public static final RegistryObject<SoundEvent> PICKUP_START=SOUNDS.register("pickup_start",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_start")));
 public static final RegistryObject<SoundEvent> PICKUP_STOP=SOUNDS.register("pickup_stop",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_stop")));
 public static final RegistryObject<SoundEvent> PICKUP_SWITCH=SOUNDS.register("pickup_switch",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_switch")));
 public static final RegistryObject<SoundEvent> PICKUP_ENGINE=SOUNDS.register("pickup_engine",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_engine")));
 public static final RegistryObject<SoundEvent> PICKUP_REV=SOUNDS.register("pickup_rev",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_rev")));
 public static final RegistryObject<SoundEvent> PICKUP_DOOR_OPEN=SOUNDS.register("pickup_door_open",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_door_open")));
 public static final RegistryObject<SoundEvent> PICKUP_DOOR_CLOSE=SOUNDS.register("pickup_door_close",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_door_close")));
 public static final RegistryObject<SoundEvent> PICKUP_GATE_OPEN=SOUNDS.register("pickup_gate_open",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_gate_open")));
 public static final RegistryObject<SoundEvent> PICKUP_GATE_CLOSE=SOUNDS.register("pickup_gate_close",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"pickup_gate_close")));
 public static final RegistryObject<Block> SNOWMOBILE_LIGHT=BLOCKS.register("snowmobile_light",SnowmobileLightBlock::new);
 public static final RegistryObject<Item> SNOWMOBILE=ITEMS.register("snowmobile",SnowmobileItem::new);
 public static final Map<DyeColor,RegistryObject<Item>> SNOWMOBILE_COLORS=new EnumMap<>(DyeColor.class);
 public static final Map<DyeColor,RegistryObject<Item>> BOARD_COLORS=new EnumMap<>(DyeColor.class), SKI_COLORS=new EnumMap<>(DyeColor.class);
 static {for(DyeColor c:DyeColor.values()){
  PICKUP_COLORS.put(c,ITEMS.register(c.getName()+"_expedition_pickup",()->new PickupItem(c.getId())));
  SNOWMOBILE_COLORS.put(c,ITEMS.register(c.getName()+"_snowmobile",()->new SnowmobileItem(c.getId())));
  BOARD_COLORS.put(c,ITEMS.register(c.getName()+"_snowboard",()->new AlpineItem(true,c.getId())));
  SKI_COLORS.put(c,ITEMS.register(c.getName()+"_skis",()->new AlpineItem(false,c.getId())));
 }}
 public static final RegistryObject<Item> SKI_POLE=ITEMS.register("ski_pole",SkiPoleItem::new);
 public static final RegistryObject<Item> SNOWBOARD=ITEMS.register("snowboard",()->new AlpineItem(true,-1)), SKIS=ITEMS.register("skis",()->new AlpineItem(false,-1));
 public static final RegistryObject<EntityType<AlpineEntity>> ALPINE=VEHICLES.register("alpine_gear",()->EntityType.Builder.<AlpineEntity>of(AlpineEntity::new,MobCategory.MISC).sized(.9f,.24f).clientTrackingRange(12).updateInterval(1).build(ID+":alpine_gear"));
 public static final RegistryObject<SoundEvent> SNOWMOBILE_ENGINE=SOUNDS.register("snowmobile_engine",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"snowmobile_engine")));
 public static final RegistryObject<SoundEvent> SNOWMOBILE_ENGINE_REV=SOUNDS.register("snowmobile_engine_rev",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"snowmobile_engine_rev")));
 public static final RegistryObject<SoundEvent> ALPINE_DRIFT=SOUNDS.register("alpine_drift",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"alpine_drift")));
 public static final RegistryObject<SoundEvent> POWER_JUMP=SOUNDS.register("power_jump",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"power_jump")));
 public static final RegistryObject<SoundEvent> CABLE_MOTOR=SOUNDS.register("cable_motor",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"cable_motor")));
 public static final RegistryObject<Item> MANUAL=ITEMS.register("field_manual",ManualItem::new);
 public static final RegistryObject<SoundEvent> ALPINE_SLIDE=SOUNDS.register("alpine_slide",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"alpine_slide")));
 public static final RegistryObject<CableAnchorBlock> CABLE_STATION=BLOCKS.register("cable_station",()->new CableAnchorBlock(true,BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3F).noOcclusion()));
 public static final RegistryObject<CableAnchorBlock> CABLE_SUPPORT=BLOCKS.register("cable_support",()->new CableAnchorBlock(false,BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3F).noOcclusion()));
 public static final RegistryObject<Item> CABLE_STATION_ITEM=ITEMS.register("cable_station",()->new BlockItem(CABLE_STATION.get(),new Item.Properties()));
 public static final RegistryObject<Item> CABLE_SUPPORT_ITEM=ITEMS.register("cable_support",()->new BlockItem(CABLE_SUPPORT.get(),new Item.Properties()));
 public static final RegistryObject<Item> CABLE_LINKER=ITEMS.register("cable_linker",CableLinkItem::new);
 public static final RegistryObject<BlockEntityType<CableAnchorEntity>> CABLE_ANCHOR_ENTITY=ENTITIES.register("cable_anchor",()->BlockEntityType.Builder.of(CableAnchorEntity::new,CABLE_STATION.get(),CABLE_SUPPORT.get()).build(null));
 public static final RegistryObject<EntityType<CableCabin>> CABLE_CABIN=VEHICLES.register("cable_cabin",()->EntityType.Builder.<CableCabin>of(CableCabin::new,MobCategory.MISC).sized(2.5F,.24F).clientTrackingRange(40).updateInterval(1).build(ID+":cable_cabin"));
 public static final RegistryObject<CableControllerBlock> CONTROLLER=BLOCKS.register("cable_controller",()->new CableControllerBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3F).noOcclusion()));
 public static final RegistryObject<Item> CONTROLLER_ITEM=ITEMS.register("cable_controller",()->new BlockItem(CONTROLLER.get(),new Item.Properties()));
 public static final RegistryObject<CableControllerBlock> DISPLAY=BLOCKS.register("cable_display",()->new CableControllerBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(2F).noOcclusion(),true));
 public static final RegistryObject<Item> DISPLAY_ITEM=ITEMS.register("cable_display",()->new BlockItem(DISPLAY.get(),new Item.Properties()));
 public static final RegistryObject<BlockEntityType<CableControllerEntity>> CONTROLLER_ENTITY=ENTITIES.register("cable_controller",()->BlockEntityType.Builder.of(CableControllerEntity::new,CONTROLLER.get(),DISPLAY.get()).build(null));
 public static final RegistryObject<MenuType<CableControlMenu>> CONTROL_MENU=MENUS.register("cable_controller",()->IForgeMenuType.create(CableControlMenu::new));
 public static final RegistryObject<GearRackBlock> POLE_RACK=BLOCKS.register("pole_rack",()->new GearRackBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(2).noOcclusion(),0));
 public static final RegistryObject<GearRackBlock> SKI_RACK=BLOCKS.register("ski_rack",()->new GearRackBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(2).noOcclusion(),1));
 public static final RegistryObject<GearRackBlock> BOARD_RACK=BLOCKS.register("snowboard_rack",()->new GearRackBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(2).noOcclusion(),2));
 public static final RegistryObject<Item> POLE_RACK_ITEM=ITEMS.register("pole_rack",()->new BlockItem(POLE_RACK.get(),new Item.Properties()));
 public static final RegistryObject<Item> SKI_RACK_ITEM=ITEMS.register("ski_rack",()->new BlockItem(SKI_RACK.get(),new Item.Properties()));
 public static final RegistryObject<Item> BOARD_RACK_ITEM=ITEMS.register("snowboard_rack",()->new BlockItem(BOARD_RACK.get(),new Item.Properties()));
 public static final RegistryObject<BlockEntityType<GearRackEntity>> RACK_ENTITY=ENTITIES.register("gear_rack",()->BlockEntityType.Builder.of(GearRackEntity::new,POLE_RACK.get(),SKI_RACK.get(),BOARD_RACK.get()).build(null));
 public static final RegistryObject<MenuType<GearRackMenu>> RACK_MENU=MENUS.register("gear_rack",()->IForgeMenuType.create(GearRackMenu::new));
 public static final RegistryObject<Item> RETIRED_LAUNCHER=ITEMS.register("snowball_launcher",()->new Item(new Item.Properties().stacksTo(1))); // save-compatible inert legacy item
 public static final RegistryObject<Item> PICKUP_BED_BAR=ITEMS.register("pickup_bed_bar",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> PICKUP_BEACON=ITEMS.register("pickup_beacon",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> PICKUP_ROOF_LIGHTS=ITEMS.register("pickup_roof_lights",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> PICKUP_PLOW=ITEMS.register("pickup_plow",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> TRAILER_ITEM=ITEMS.register("cargo_trailer",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> PLOW_ITEM=ITEMS.register("snow_plow",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> BEACON_ITEM=ITEMS.register("amber_beacon",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> ATTACHMENT_TOOL=ITEMS.register("attachment_tool",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<EntityType<SnowTrailer>> TRAILER=VEHICLES.register("cargo_trailer",()->EntityType.Builder.<SnowTrailer>of(SnowTrailer::new,MobCategory.MISC).sized(1.6f,.95f).clientTrackingRange(12).updateInterval(1).build(ID+":cargo_trailer"));
 public static final RegistryObject<VendorBlock> VENDOR=BLOCKS.register("ski_vendor",()->new VendorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3F).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),VendorBlock.Kind.SKI));
 public static final RegistryObject<Item> VENDOR_ITEM=ITEMS.register("ski_vendor",()->new BlockItem(VENDOR.get(),new Item.Properties()));
 public static final RegistryObject<VendorBlock> CABLE_VENDOR=BLOCKS.register("cable_vendor",()->new VendorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3F).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),VendorBlock.Kind.CABLE));
 public static final RegistryObject<Item> CABLE_VENDOR_ITEM=ITEMS.register("cable_vendor",()->new BlockItem(CABLE_VENDOR.get(),new Item.Properties()));
 public static final RegistryObject<VendorBlock> VEHICLE_VENDOR=BLOCKS.register("vehicle_vendor",()->new VendorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3F).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK),VendorBlock.Kind.VEHICLE));
 public static final RegistryObject<Item> VEHICLE_VENDOR_ITEM=ITEMS.register("vehicle_vendor",()->new BlockItem(VEHICLE_VENDOR.get(),new Item.Properties()));
 public static final RegistryObject<MenuType<CargoMenu>> CARGO_MENU=MENUS.register("cargo_trailer",()->IForgeMenuType.create(CargoMenu::new));
 public static final RegistryObject<MenuType<VendorMenu>> VENDOR_MENU=MENUS.register("ski_vendor",()->IForgeMenuType.create(VendorMenu::new));
 public static final RegistryObject<CreativeModeTab> TAB=TABS.register("skiing",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.daldonsskiing")).icon(()->new ItemStack(SNOWBOARD.get())).displayItems((p,o)->{
  o.accept(MANUAL.get());o.accept(PICKUP.get());for(var c:DyeColor.values())o.accept(PICKUP_COLORS.get(c).get());o.accept(PICKUP_BED_BAR.get());o.accept(PICKUP_BEACON.get());o.accept(PICKUP_ROOF_LIGHTS.get());o.accept(PICKUP_PLOW.get());o.accept(TRAILER_ITEM.get());o.accept(PLOW_ITEM.get());o.accept(BEACON_ITEM.get());o.accept(ATTACHMENT_TOOL.get());o.accept(VENDOR_ITEM.get());o.accept(VEHICLE_VENDOR_ITEM.get());o.accept(CABLE_VENDOR_ITEM.get());o.accept(CABLE_STATION_ITEM.get());o.accept(CABLE_SUPPORT_ITEM.get());o.accept(CABLE_LINKER.get());o.accept(CONTROLLER_ITEM.get());o.accept(DISPLAY_ITEM.get());o.accept(SNOWMOBILE.get());o.accept(SNOWBOARD.get());o.accept(SKIS.get());o.accept(SKI_POLE.get());o.accept(POLE_RACK_ITEM.get());o.accept(SKI_RACK_ITEM.get());o.accept(BOARD_RACK_ITEM.get());for(var c:DyeColor.values()){o.accept(SNOWMOBILE_COLORS.get(c).get());o.accept(BOARD_COLORS.get(c).get());o.accept(SKI_COLORS.get(c).get());}
 }).build());
 public Skiing(){net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT,ClientOptions.SPEC,"daldonsskiing-client.toml");var b=FMLJavaModLoadingContext.get().getModEventBus();BLOCKS.register(b);ITEMS.register(b);VEHICLES.register(b);ENTITIES.register(b);MENUS.register(b);SOUNDS.register(b);TABS.register(b);SnowmobileNetwork.init();}
}
