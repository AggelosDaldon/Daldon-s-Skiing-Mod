"""Generate the V3 articulated drawbar and original V2.5 warning beacon.
Run from the root with the original user-provided asset packs available."""
import json,base64,io,gzip,struct
from pathlib import Path
import numpy as np
from PIL import Image
from model_icons import FACES,cube,transform
dest=Path("src/main/resources/assets/daldonsskiing/expedition")
sign=np.array([-1,1,-1.])
def load(path,select,offset, split=False):
 data=json.load(open(path));lookup={e['uuid']:e for e in data['elements']};groups={}
 def walk(g):
  if isinstance(g,str):return
  name=g['name'];pivot=np.array(g['origin'])
  for child in g['children']:
   if not isinstance(child,str):walk(child);continue
   if not select(name):continue
   e=lookup[child];n=e['name'];group=name
   if split and (n in ('trailer_tongue','trailer_swivel_eye','trailer_yoke') or n.startswith('trailer_drawbar_') and n!='trailer_drawbar_crossbrace'):group='trailer_drawbar'
   # The complete parking jack remains attached to the same deforming tongue;
   # its bracket, crank, sleeve, shaft and foot retain their original texture.
   if split and n.startswith('parking_leg_') and name not in ('trailer_support_shaft','trailer_support_foot'):group='trailer_support_mount'
   key=(group,0);p,verts=groups.setdefault(key,(pivot,[]))
   m=transform(e.get('rotation',[0,0,0]),e['origin']);pts=cube(e['from'],e['to'])@m[:3,:3].T+m[:3,3]
   for f,q in e['faces'].items():
    if f not in FACES or q.get('texture') is None:continue
    idx,norm=FACES[f];u,v,U,V=q['uv'];uvs=np.array([[u,v],[U,v],[U,V],[u,V]],float)/2048
    verts.append(np.concatenate([(pts[idx]-p)*sign/16,np.tile((m[:3,:3]@norm)*sign,(4,1)),uvs],axis=1))
 for g in data['outliner']:walk(g)
 return groups,data
def write(name,groups,offset):
 with gzip.GzipFile(dest/(name+'.mesh.gz'),'wb',mtime=0) as d:
  d.write(struct.pack('>i',len(groups)))
  for (name,mat),(p,verts) in sorted(groups.items()):
   name=name.encode();d.write(struct.pack('>H',len(name)));d.write(name)
   d.write(struct.pack('>B3fi',mat,*((p-offset)*sign/16),len(verts)*4));d.write(np.asarray(verts,dtype='>f4').tobytes())
root=Path('../new_vehicle_inputs/v3/universal_trailer')
g,_=load(root/'Expedition_Trailer_Stage_3_Towing.bbmodel',lambda n:True,[0,0,35.75],True)
park,_=load(root/'Expedition_Trailer_Stage_3_Parked.bbmodel',lambda n:n in ('trailer_support_shaft','trailer_support_foot'),[0,0,35.75])
for k,v in park.items():g[(k[0]+'_parked',k[1])]=v
write('trailer',g,np.array([0,0,35.75]))
if '--trailer-only' in __import__('sys').argv:raise SystemExit(0)
g,d=load(Path('../upload/Black_Expedition_Pickup_V2.5_1to1 (1).bbmodel'),lambda n:n.startswith('beacon_'),[0,40.5,7.75])
write('beacon_legacy',g,np.array([0,40.5,7.75]))
a=Image.open(io.BytesIO(base64.b64decode(d['textures'][0]['source'].split(',',1)[1]))).convert('RGBA')
# Preserve full original texture mapping.
a.save(dest/'beacon_legacy_atlas.png',optimize=True)
print('Legacy beacon groups',list(g))
