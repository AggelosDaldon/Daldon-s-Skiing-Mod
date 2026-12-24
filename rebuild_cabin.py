import json,struct,math
from pathlib import Path
import numpy as np
from PIL import Image,ImageDraw
root=Path('skiing/src/main/resources')
res=root/'assets/daldonsskiing'
def dump(p,v):
 p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(v,indent=2))
raw=Path('cabin/Vintage_Cable_Car_v2_Animated.glb').read_bytes();l=struct.unpack_from('<I',raw,12)[0];d=json.loads(raw[20:20+l]);buf=raw[28+l:]
def view(i):
 v=d['bufferViews'][i];o=v.get('byteOffset',0);return buf[o:o+v['byteLength']]
def acc(i):
 a=d['accessors'][i];return np.frombuffer(view(a['bufferView']),dtype={5126:'<f4',5123:'<u2',5125:'<u4',5121:'u1'}[a['componentType']],offset=a.get('byteOffset',0),count=a['count']*{'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}[a['type']]).reshape(a['count'],-1)
def matrix(n):
 if 'matrix' in n:return np.array(n['matrix']).reshape(4,4).T
 x,y,z,w=n.get('rotation',[0,0,0,1]);m=np.eye(4);m[:3,:3]=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])@np.diag(n.get('scale',[1,1,1]));m[:3,3]=n.get('translation',[0,0,0]);return m
tex=res/'textures/entity/cable';tex.mkdir(parents=True,exist_ok=True)
for i,m in enumerate(d['materials']):
 p=m['pbrMetallicRoughness']
 if 'baseColorTexture' in p:(tex/f'm{i}.png').write_bytes(view(d['images'][d['textures'][p['baseColorTexture']['index']]['source']]['bufferView']))
 else:Image.new('RGBA',(16,16),tuple(int(255*min(1,x)**(1/2.2)) for x in p.get('baseColorFactor',[1,1,1,1]))).save(tex/f'm{i}.png')
batches={}
def visit(i,parent,door=0):
 n=d['nodes'][i];M=parent@matrix(n)
 if n['name']=='Sliding_Door_Left':door=-1
 if n['name']=='Sliding_Door_Right':door=1
 if 'mesh' in n and not n['name'].startswith('Seat'):
  for p in d['meshes'][n['mesh']]['primitives']:
   a=p['attributes'];pos=acc(a['POSITION'])@M[:3,:3].T+M[:3,3];norm=acc(a['NORMAL'])@np.linalg.inv(M[:3,:3]);norm/=np.linalg.norm(norm,axis=1)[:,None];uv=acc(a['TEXCOORD_0'])
   # Minecraft model faces front at -Z; rotate glTF around Y 180 degrees
   pos[:,[0,2]]*=-1;norm[:,[0,2]]*=-1
   inds=acc(p['indices']).reshape(-1,3)
   data=batches.setdefault((p['material'],-door),[])
   for tri in inds:
    for j in (*tri,tri[-1]):data.append([*pos[j],*norm[j],*uv[j]])
 for ch in n.get('children',[]):visit(ch,M,door)
for i in d['scenes'][d.get('scene',0)]['nodes']:visit(i,np.eye(4))
# Original industrial stand-up cabin: full floor, brass hand rails and roof mechanics.
def box(x0,y0,z0,x1,y1,z1,m,door=0):
 pts=[(x0,y0,z0),(x1,y0,z0),(x1,y1,z0),(x0,y1,z0),(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)]
 faces=[([0,3,2,1],(0,0,-1)),([4,5,6,7],(0,0,1)),([0,4,7,3],(-1,0,0)),([1,2,6,5],(1,0,0)),([0,1,5,4],(0,-1,0)),([3,7,6,2],(0,1,0))]
 for ids,norm in faces:
  for i,uv in zip(ids,[(0,1),(0,0),(1,0),(1,1)]):batches.setdefault((m,door),[]).append([*pts[i],*norm,*uv])
for side in [-1,1]:
 x=side*1.12
 # Wall-mounted grab bars, free floor space.
 box(x-.04,1.08,-.92,x+.04,1.15,.92,4)
 for z in [-.88,0,.88]:
  box(min(x,side*1.22),1.04,z-.035,max(x,side*1.22),1.18,z+.035,7)
 # Recessed plate outline and riveted exterior.
 for z in [-.77,.77]:
  for y in [.38,.78]:
   box(side*1.30-.023,y-.025,z-.025,side*1.30+.023,y+.025,z+.025,4)
 box(side*1.30-.023,.29,-.89,side*1.30+.023,.35,.89,7)
 # Roof protective rib and corner housings.
 box(side*.95-.075,2.4,-.78,side*.95+.075,2.53,.78,5)
 for z in [-.82,.82]:
  box(side*.95-.14,2.37,z-.13,side*.95+.14,2.52,z+.13,7)
# Rear rail and ceiling hand grips.
box(-.90,1.08,1.08,.90,1.15,1.16,4)
for z in [-.64,.64]:
 box(-.86,1.91,z-.045,.86,1.98,z+.045,7)
 for x in [-.80,.80]:box(x-.035,1.95,z-.035,x+.035,2.10,z+.035,4)
# Warm red/brown paint with weathered Minecraft-pixel contrasts.
for i,base in [(2,(138,50,35)),(3,(83,39,29)),(8,(165,66,42)),(4,(181,146,78)),(5,(48,56,53)),(7,(112,119,108))]:
 p=tex/f'm{i}.png';im=Image.open(p).convert('RGBA');arr=np.array(im,dtype=float);old=arr[:,:,:3];shade=old.mean(axis=2);shade=(shade-shade.mean())*.92
 arr[:,:,:3]=np.clip(np.array(base)+shade[:,:,None],0,255);Image.fromarray(arr.astype('uint8'),'RGBA').save(p)
out=res/'models/entity/cable_cabin.bin' ;out.parent.mkdir(parents=True,exist_ok=True)
with out.open('wb') as f:
 f.write(struct.pack('>i',len(batches)))
 for (m,door),verts in sorted(batches.items(),key=lambda x:x[0][0]==6):
  f.write(struct.pack('>iii',m,door,len(verts)));f.write(np.array(verts,dtype='>f4').tobytes())
print('mesh',out.stat().st_size,len(batches),'batches')
