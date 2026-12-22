package com.daldon.skiing;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.EquipmentSlot;
public final class SkiClothing extends ArmorItem {
 final DyeColor color;final String kind;
 public SkiClothing(DyeColor c,String kind,Type t){super(Material.INSTANCE,t,new Item.Properties().stacksTo(1));color=c;this.kind=kind;}
 @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c){c.accept(new com.daldon.skiing.client.SkiClothingModel());}
 @Override public String getArmorTexture(ItemStack stack,Entity e,EquipmentSlot slot,String type){return Skiing.ID+":textures/models/armor/"+color.getName()+(kind.equals("goggle_hat")?"_goggles":kind.equals("ski_boots")?"_boots":slot==EquipmentSlot.LEGS?"_layer_2":"_layer_1")+".png";}
 enum Material implements ArmorMaterial {
 INSTANCE;
 public int getDurabilityForType(Type t){return switch(t){case HELMET->77;case CHESTPLATE->112;case LEGGINGS->105;case BOOTS->91;};}
 public int getDefenseForType(Type t){return switch(t){case HELMET,BOOTS->1;case CHESTPLATE->3;case LEGGINGS->2;};}
 public int getEnchantmentValue(){return 12;}
 public SoundEvent getEquipSound(){return SoundEvents.ARMOR_EQUIP_LEATHER;}
 public Ingredient getRepairIngredient(){return Ingredient.of(Items.LEATHER);}
 public String getName(){return Skiing.ID+":ski_clothing";}
 public float getToughness(){return 0;}
 public float getKnockbackResistance(){return 0;}
 }
}
