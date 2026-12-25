"""Generate exact model-local cuboid bounds for interactive geometry; run with V3 model pack."""
import json,sys,zipfile,collections
from pathlib import Path
import numpy as np
from model_icons import cube,transform
z=zipfile.ZipFile(sys.argv[1])
sources={
 'PICKUP_TRAVEL':'01_roof_tents/pickup/travel_geometry.json',
 'PICKUP_TENT':'01_roof_tents/pickup/deployed_door_closed_geometry.json',
 'PICKUP_TENT_OPEN':'01_roof_tents/pickup/deployed_door_open_geometry.json',
 'JEEP_TRAVEL':'01_roof_tents/jeep/travel_geometry.json',
 'JEEP_TENT':'01_roof_tents/jeep/deployed_door_closed_geometry.json',
 'JEEP_TENT_OPEN':'01_roof_tents/jeep/deployed_door_open_geometry.json',
 'CAMPER':'04_NORDCREST_camper/all_groups_geometry.json',
 'PICKUP_ELECTRONICS':'02_electronics/pickup/all_geometry.json','JEEP_ELECTRONICS':'02_electronics/jeep/all_geometry.json'}
# Use actual cuboids; aggregate grate treads and ladder zones only (each step remains separate).
def bounds(p):
 m=transform(p['rot'],p['pivot']);v=cube(p['xyz'],np.array(p['xyz'])+p['whd'])@m[:3,:3].T+m[:3,3]
 return np.min(v,0),np.max(v,0)
def merge(items):return np.min([x[0] for x in items],0),np.max([x[1] for x in items],0)
def fmt(v):return ','.join(f'{x:.4f}' for x in [*v[0],*v[1]])
lines=['package com.daldon.skiing.multimedia;','import net.minecraft.world.phys.AABB;','import java.util.*;','/** Generated from the provided V3 geometry, coordinates in model units. */','public final class ModuleGeometry {',' public record Part(String group,AABB box){}',' private static Part p(String group,double a,double b,double c,double d,double e,double f){return new Part(group,new AABB(a,b,c,d,e,f));}']
for label,path in sources.items():
 d=json.loads(z.read(path));parts=collections.defaultdict(list);physical=[]
 for p in d['parts']:
  g=p['group'];b=bounds(p);parts[g].append(b)
  if p['name'].startswith('camp_button_'):parts[p['name']].append(b)
  if p['name'] in ('lounge_seat_cushion','lounge_storage_lid','rear_storage_cupboard','rear_storage_counter','rear_cupboard_door_0','rear_cupboard_door_1','loft_storage_cupboard'):parts[p['name']].append(b)
  if label.endswith('ELECTRONICS'):continue
  tent=g.startswith('tent_')
  if tent:
   good=g in {'tent_base','tent_extension_floor','tent_floor_liner','tent_canvas','tent_windows','tent_rainfly','tent_roof_gables','tent_deployed_hard_shell','tent_closed_cover','tent_entry_door','tent_bedding','tent_crafting_station','tent_heater_housing'}
  else:
   good=g in {'camper_shell','camper_windows','camper_cabover','camper_roof','camper_skylight','camper_entry_door','camper_floor_liner','camper_crafting_station','camper_heater_housing','camper_bed','camper_interior_storage','camper_loft_access','camper_frame'}
  if good or g=='tent_ladder' and ('ladder_rung_' in p['name'] or 'ladder_top_hook_' in p['name']):physical.append((g,b))
 if label=='CAMPER':
  stairs=collections.defaultdict(list)
  for p in d['parts']:
   if p['group']=='camper_side_steps_deployed' and p['name'].startswith('stair_'):
    stairs[p['name'].split('_')[1]].append(bounds(p))
  for step,bs in stairs.items():physical.append(('camper_side_steps_deployed',merge(bs)))
 # Exact element bounds for ray targets rather than the group envelope. Separate initialization per model.
 def emit(kind,entries):
  key=f'{label}_{kind}'
  lines.append(f' public static final List<Part> {key}=make_{key}();')
  lines.append(f' private static List<Part> make_{key}(){{return List.of('+','.join('p("'+g+'",'+fmt(b)+')' for g,b in entries)+');}')
 emit('PICK',[(g,b) for g,bs in parts.items() for b in bs])
 emit('SOLID',physical)
lines+=[' public static AABB group(List<Part> parts,String name){AABB box=null;for(Part p:parts)if(p.group.equals(name))box=box==null?p.box:box.minmax(p.box);return box;}',' private ModuleGeometry(){}','}']
Path('src/main/java/com/daldon/skiing/multimedia/ModuleGeometry.java').write_text('\n'.join(lines)+'\n')
