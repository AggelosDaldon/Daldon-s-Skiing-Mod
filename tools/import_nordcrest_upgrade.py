"""Import the user-supplied NORDCREST pack into the existing group-mesh format.
No external models: preserve each source cuboid, UV, pivot, dye atlas and independent state.
"""
import collections,gzip,io,json,struct,sys,zipfile
from pathlib import Path
import numpy as np
from PIL import Image
from model_icons import FACES,cube,transform,bbfaces,scene,atlas,save
z=zipfile.ZipFile(sys.argv[1]);out=Path('src/main/resources/assets/daldonsskiing/expedition');out.mkdir(exist_ok=True)
sign=np.array([-1.,1.,-1.])
def load(n):return json.loads(z.read(n))
def vertices(p,pivot,w,h):
 m=transform(p['rot'],p['pivot']);pts=cube(p['xyz'],np.array(p['xyz'])+p['whd'])@m[:3,:3].T+m[:3,3]
 for f,(u,v,du,dv) in p['faces'].items():
  if f not in FACES or f in p.get('hidden_faces',[]):continue
  idx,n=FACES[f];uv=np.array([[u,v],[u+du,v],[u+du,v+dv],[u,v+dv]],float)/[w,h];normal=(m[:3,:3]@n)*sign
  yield np.concatenate([(pts[idx]-pivot)*sign/16,np.tile(normal,(4,1)),uv],axis=1)
def group_data(data,exclude=lambda p:False):
 groups=collections.defaultdict(list)
 for p in data['parts']:
  if exclude(p):continue
  g=p['group'];mat=2 if p['mat']=='window' else 0;pivot=np.array(data['groups'][g]);shell=g in ('camper_shell','camper_cabover','camper_roof','tent_canvas','tent_rainfly','tent_roof_gables')
  for quad in vertices(p,pivot,data['width'],data['height']):
   target=g
   if shell:
    center=np.array([0,39,24]) if g.startswith('camper_') else np.array([14,57,6])
    point=quad[:,:3].mean(axis=0)*16*sign+pivot;normal=quad[0,3:6]*sign
    if np.dot(center-point,normal)>0.3:target=g+'_inside'
   groups[(target,mat)].append(quad)
   if target!=g:data['groups'][target]=data['groups'][g]
 return [(name,mat,np.array(data['groups'][name]),verts) for (name,mat),verts in sorted(groups.items()) if verts]
def encode(groups,offset=(0,0,0)):
 d=io.BytesIO();d.write(struct.pack('>i',len(groups)))
 for name,mat,pivot,quads in groups:
  b=name.encode();p=(pivot-np.array(offset))*sign/16;d.write(struct.pack('>H',len(b)));d.write(b);d.write(struct.pack('>B3fi',mat,*p,len(quads)*4));d.write(np.asarray(quads,dtype='>f4').tobytes())
 return gzip.compress(d.getvalue(),compresslevel=9,mtime=0)
def mesh(path,name,offset=(0,0,0),exclude=lambda p:False):
 d=load(path);groups=group_data(d,exclude);(out/(name+'.mesh.gz')).write_bytes(encode(groups,offset));print(name,len(groups),sum(len(q) for _,_,_,q in groups),'quads')
def copy(root,name):
 (out/(name+'_atlas.png')).write_bytes(z.read(root+'/atlas.png'))
 for f in z.namelist():
  if f.startswith(root+'/dyes/') and f.endswith('.png'):(out/(name+'_dye_'+Path(f).name)).write_bytes(z.read(f))
  elif f.startswith(root+'/liveries/') and f.endswith('.png'):(out/(name+'_decal_'+Path(f).name)).write_bytes(z.read(f))
  elif f.startswith(root+'/') and f.endswith('_emissive.png'):(out/(name+'_'+Path(f).name)).write_bytes(z.read(f))
for model in ['pickup','jeep']:
 root='01_roof_tents/'+model;name='nord_tent_'+model;copy(root,name)
 for f,label in [('travel','travel'),('deployed_door_closed','closed'),('deployed_door_open','open')]:mesh(root+'/'+f+'_geometry.json',name+'_'+label)
 root='02_electronics/'+model;name='nord_electronics_'+model;copy(root,name);mesh(root+'/all_geometry.json',name)
root='03_snowmobile_transport_trailer';copy(root,'nord_carrier');mesh(root+'/towing_ramp_closed_geometry.json','nord_carrier_closed',(0,0,57.3));mesh(root+'/loading_ramp_open_geometry.json','nord_carrier_open',(0,0,57.3))
root='04_NORDCREST_camper';copy(root,'nord_camper');mesh(root+'/all_groups_geometry.json','nord_camper')
# Preserve original base mesh verbatim except specifically hidden groups / parts while camper fitted.
# Group-level filtering happens in Java. Split exact bumper/hitch/lamp element quads out of the chassis group.
base=json.load(open(Path(__file__).parent/'model_source'/'pickup_geometry.json'));meta=load(root+'/integration.json');prefix=tuple(meta['hidden_vehicle_element_prefixes'])
remove=collections.defaultdict(set)
for p in base['parts']:
 if p['name'].startswith(prefix):
  g=p['group'];pivot=np.array(base['groups'][g]);
  for q in vertices(p,pivot,2048,2048):remove[g].add(tuple(np.round(q.flatten(),5)))
raw=io.BytesIO(gzip.decompress((out/'pickup.mesh.gz').read_bytes()));read=lambda fmt:struct.unpack(fmt,raw.read(struct.calcsize(fmt)));groups=[];removed=0
for _ in range(read('>i')[0]):
 n=read('>H')[0];name=raw.read(n).decode();mat,x,y,zz,n=read('>B3fi');q=np.frombuffer(raw.read(n*32),dtype='>f4').reshape(-1,4,8);kept=[]
 for v in q:
  if tuple(np.round(v.astype(float).flatten(),5)) in remove[name]:removed+=1
  else:kept.append(v)
 if kept:groups.append((name,mat,np.array([x,y,zz])/sign*16,kept))
(out/'pickup_camper_base.mesh.gz').write_bytes(encode(groups));print('original bumper/hitch/lamp quads removed:',removed)
# Export model metadata verbatim as resources for source-aligned tuning and traceability.
for f in z.namelist():
 if f.endswith('integration.json'):
  n=f.replace('/integration.json','').replace('/','_');(out/(n+'_integration.json')).write_bytes(z.read(f))
# Generate original item icons from exact models supplied, not temporary vanilla icons.
icons={'display':'02_electronics/pickup/pickup_multimedia.bbmodel','antenna':'02_electronics/pickup/pickup_antenna.bbmodel','rear_camera':'02_electronics/pickup/pickup_reverse_camera.bbmodel','roof_tent':'01_roof_tents/pickup/pickup_tent_travel.bbmodel','camper':'04_NORDCREST_camper/NORDCREST_camper_travel.bbmodel','carrier':'03_snowmobile_transport_trailer/snowmobile_trailer_towing_ramp_closed.bbmodel'}
for name,path in icons.items():
 try:
  model=load(path);faces=bbfaces(model);tex=atlas(model);icon=scene(faces,tex,cam=(.85,.45,1.8) if name=='rear_camera' else (1.1,.95,-1.45))();item='snowmobile_transport_trailer' if name=='carrier' else 'expedition_attachment_'+name;save(icon,item);(out.parent/'models/item'/f'{item}.json').write_text(json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/'+item}}))
 except Exception as e:print('icon error',name,e)
