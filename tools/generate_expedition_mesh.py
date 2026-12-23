"""Generate compact animated group meshes from the supplied V3 vehicle pack.
The BB geometry, UV rectangles, textures, and pivots are preserved. Run from repo root.
"""
import json,struct,gzip,sys,zipfile,io
from pathlib import Path
from collections import defaultdict
import numpy as np
import random
from PIL import Image
from model_icons import FACES,cube,transform
src=Path(sys.argv[1] if len(sys.argv)>1 else '../new_vehicle_inputs')
out=Path('src/main/resources/assets/daldonsskiing')
dest=out/'expedition';dest.mkdir(exist_ok=True)
sign=np.array([-1,1,-1.])
def face_vertices(lo,hi,rot,pivot,faces,group_pivot,material,kind,partname):
 m=transform(rot,pivot)
 pts=cube(lo,hi)@m[:3,:3].T+m[:3,3]
 for f,uv in faces.items():
  if f not in FACES:continue
  idx,n=FACES[f];u,v,U,V=uv;uvs=np.array([[u,v],[U,v],[U,V],[u,V]],float)/2048
  norm=(m[:3,:3]@n)*sign
  result=np.concatenate([(pts[idx]-group_pivot)*sign/16,np.tile(norm,(4,1)),uvs],axis=1)
  yield result
def write(groups,offset=(0,0,0)):
 d=io.BytesIO();d.write(struct.pack('>i',len(groups)))
 for (group,mat),(pivot,verts) in sorted(groups.items()):
  name=group.encode();d.write(struct.pack('>H',len(name)));d.write(name)
  p=(np.array(pivot)-offset)*sign/16
  d.write(struct.pack('>B3fi',mat,*p,len(verts)*4));d.write(np.asarray(verts,dtype='>f4').tobytes())
 return gzip.compress(d.getvalue(),compresslevel=9,mtime=0)
for typ in ['pickup','jeep']:
 root=src/'v3'/typ
 data=json.load(open(root/'geometry.json'))
 groups=defaultdict(list)
 rng=random.Random(9217)
 for p in data['parts']:
  g=p['group'];mat=p['mat']
  if g.startswith('trailer_'):continue
  tag=1 if mat=='body' else 2 if mat=='glass' else 3 if mat=='seat' else 0
  pivot=np.array(data['groups'][g]);pos=np.array(p['xyz']);hi=pos+np.array(p['whd'])
  faces={f:(u,v,u+w,v+h) for f,(u,v,w,h) in p['faces'].items()}
  key=(g,tag);verts=list(face_vertices(pos,hi,p['rot'],p['pivot'],faces,pivot,mat,typ,p['name']));groups[key].extend(verts)
  hood=p['name'].startswith('hood')
  dirt='bumper' in p['name'] or (g.endswith('_wheel') and mat in ('rubber','tread'))
  if hood or dirt:
   for q in verts:
    if hood and q[0,4]<.7:continue
    u=q[1,:3]-q[0,:3];v=q[3,:3]-q[0,:3];area=np.linalg.norm(np.cross(u,v))
    if area<.006:continue
    count=min(18,max(1,int(area*22)))
    for k in range(count):
     w=min(.35,.035/max(.02,np.linalg.norm(u)));h=min(.35,.025/max(.02,np.linalg.norm(v)));a=rng.uniform(w,1-w);b=rng.uniform(h,1-h)
     center=q[0,:3]+u*a+v*b+q[0,3:6]*.002
     r=np.zeros((4,8));r[:,:3]=[center-u*w-v*h,center+u*w-v*h,center+u*w+v*h,center-u*w+v*h];r[:,3:6]=q[0,3:6];r[:,6:]=[[0,0],[1,0],[1,1],[0,1]]
     groups[(g,7 if hood else 8)].append(r)
 for key,v in groups.items():
  if key[1] in (7,8):rng.shuffle(v);groups[key]=v[:128]
 payload={key:(data['groups'][key[0]],v) for key,v in groups.items()}
 (dest/(typ+'.mesh.gz')).write_bytes(write(payload))
 # Exact supplied dyes, with transparent non-painted pixels to avoid changing other materials.
 (dest/(typ+'_atlas.png')).write_bytes((root/'atlas.png').read_bytes())
 mask=np.zeros((2048,2048),dtype=bool)
 for part in data['parts']:
  if part['mat']!='body' or part['group'].startswith('trailer_'):continue
  for u,v,w,h in part['faces'].values():mask[max(0,v-1):min(2048,v+h+1),max(0,u-1):min(2048,u+w+1)]=True
 for f in (root/'dyes').glob('*.png'):
  a=np.array(Image.open(f).convert('RGBA'));a[~mask]=[0,0,0,0]
  Image.fromarray(a).save(dest/(typ+'_dye_'+f.stem+'.png'),optimize=True)
 for f in ['interior_lights_emissive','beacon_emissive']:
  (dest/(typ+'_'+f+'.png')).write_bytes((root/(f+'.png')).read_bytes())
 seat=Image.open(root/'atlas.png').convert('RGBA'); a=np.array(seat)
 for p in data['parts']:
  if p['mat']!='seat':continue
  for u,v,w,h in p['faces'].values():
   srcpix=a[v:v+h,u:u+w,:3];lum=np.mean(srcpix.astype(float),axis=2);srcpix[:]=np.clip(105+lum[:,:,None]*1.8,0,255).astype(np.uint8)
 Image.fromarray(a).save(dest/(typ+'_seats.png'),optimize=True)
 for name in ['alpine_ridge','glacier_route','north_pass','polar_compass','summit_unit','timberline']:
  img=Image.open(src/'liveries'/typ/(name+'_light.png')).convert('RGBA')
  # colorable overlay preserving the supplied alpha silhouette
  alpha=img.getchannel('A');white=Image.new('RGBA',img.size,(255,255,255,0));white.putalpha(alpha)
  white.save(dest/(typ+'_'+name+'.png'),optimize=True)
 print(typ,len(data['parts']),len(groups),sum(len(v) for v in groups.values()),'quads')
 # exact model-based icons
 if "--mesh-only" in sys.argv:continue
 from model_icons import bb,bbfaces,scene,atlas,save
 full=next(root.glob('*Full.bbmodel')); model=bb(full)
 ignore={'cargo_1','cargo_2','cargo_3','boot_cargo_1','boot_cargo_2','boot_cargo_3','roof_cargo_1','roof_cargo_2','roof_cargo_3','roof_rack','roof_spot_mount','roof_spot_lights','roof_lamp_mount','roof_lamps','flood_mount','flood_head','flood_lens','beacon_mount','beacon_rotor','beacon_lens','plow_mount','plow_blade','plow_ram','trailer_articulation'}
 fs=bbfaces(model,ignored=ignore,paint=())
 # optional icons generated separately from exact geometry
 from model_icons import NAMES
 item='expedition_pickup' if typ=='pickup' else 'nordic_vintage_4x4'
 save(scene(fs,atlas(model),cam=(1.1,.95,-1.45))(),item)
 # use actual supplied dye atlases instead of approximate color for item artwork
 for dye in NAMES:
  save(scene(fs,np.array(Image.open(root/'dyes'/f'{dye}.png').convert('RGBA')),cam=(1.1,.95,-1.45))(),dye+'_'+item)
Image.new('RGBA',(2,2),(255,255,255,255)).save(dest/'white.png')
root=src/'v3'/'universal_trailer'
def trailer(parked):
 data=json.load(open(root/('Expedition_Trailer_Stage_3_'+('Parked' if parked else 'Towing')+'.bbmodel')))
 lookup={e['uuid']:e for e in data['elements']};groups={}
 def walk(g):
  if isinstance(g,str):return
  name=g['name'];pivot=np.array(g['origin']);verts=[]
  for child in g['children']:
   if isinstance(child,str):
    p=lookup[child];faces={f:q['uv'] for f,q in p['faces'].items() if q.get('texture') is not None}
    verts.extend(face_vertices(p['from'],p['to'],p.get('rotation',[0,0,0]),p['origin'],faces,pivot,'','trailer',p['name']))
   else:walk(child)
  if verts:groups[(name,0)]=(pivot,verts)
 for g in data['outliner']:walk(g)
 return groups
g=trailer(False);park=trailer(True)
for k,v in park.items():
 if k[0] in ('trailer_support_shaft','trailer_support_foot'):g[(k[0]+'_parked',k[1])]=v
(dest/'trailer.mesh.gz').write_bytes(write(g,np.array([0,0,35.75])))
(dest/'trailer_atlas.png').write_bytes((root/'atlas.png').read_bytes())
from model_icons import bb,bbfaces,scene,atlas,save
m=bb(root/'Expedition_Trailer_Stage_0_Parked.bbmodel');save(scene(bbfaces(m),atlas(m),cam=(1.1,.95,-1.45))(),'vintage_trailer')
