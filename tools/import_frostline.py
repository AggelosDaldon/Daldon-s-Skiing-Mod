"""Import the supplied Frostline geometry with its authored UVs and articulated groups.
V3 ships one orange atlas. Carry the prior supplied dye palettes onto the new
paint faces without altering glass, lights, instruments or hazard markings.
Usage: python tools/import_frostline.py new-v3.zip original-v1.zip
"""
exec(open('tools/import_nordcrest_upgrade.py').read().split("for model in ['pickup','jeep']:")[0])
data=load('Frostline_6x6_Full_geometry.json')
groups=collections.defaultdict(list)
for p in data['parts']:
 g=p['group'];mat=2 if p['mat']=='glass' or g.startswith('beacon_lens') else 0
 for quad in vertices(p,np.array(data['groups'][g]),data['width'],data['height']):groups[g,mat].append(quad)
(out/'frostline.mesh.gz').write_bytes(encode([(g,m,np.array(data['groups'][g]),q) for (g,m),q in sorted(groups.items())]))
(out/'frostline_integration.json').write_bytes(z.read('integration.json'))
model=load('Frostline_6x6_Full.bbmodel')
faces=bbfaces(model,ignored={'hopper_fill_stage_1','hopper_fill_stage_2','hopper_fill_stage_3'})
def read_atlas(archive,path):return np.array(Image.open(io.BytesIO(archive.read(path))).convert('RGBA'))
def paint_mask(d):
 m=np.zeros((d['height'],d['width']),bool)
 for p in d['parts']:
  if p['mat']!='paint':continue
  for u,v,w,h in p['faces'].values():m[v:v+h,u:u+w]=True
 return m
def output(img,name,tex):
 img=Image.fromarray(img,'RGBA');img.save(out/tex,optimize=True)
 save(scene(faces,np.array(img),cam=(1.25,1.05,-1.7))(),name)
 (out.parent/'models/item'/f'{name}.json').write_text(json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/'+name}}))
base=read_atlas(z,'atlas.png');output(base,'frostline_6x6','frostline_atlas.png')
glow=np.zeros_like(base)
for p in data['parts']:
 if p['group'].startswith('beacon_lens_'):
  for u,v,w,h in p['faces'].values():glow[v:v+h,u:u+w]=base[v:v+h,u:u+w]
Image.fromarray(glow,'RGBA').save(out/'frostline_beacon_lens_emissive.png',optimize=True)
for name in ['beacons','headlights','markers','roof_lights','rear_lights']:
 (out/f'frostline_{name}_emissive.png').write_bytes(z.read(name+'_emissive.png'))
if any(n.startswith('dyes/') for n in z.namelist()):
 for f in z.namelist():
  if f.startswith('dyes/') and f.endswith('.png'):output(read_atlas(z,f),Path(f).stem+'_frostline_6x6','frostline_dye_'+Path(f).name)
else:
 old=zipfile.ZipFile(sys.argv[2]);old_data=json.loads(old.read('Frostline_6x6_Full_geometry.json'))
 oldbase=read_atlas(old,'atlas.png');oldmask=paint_mask(old_data);mask=paint_mask(data)&(base[:,:,3]>0)
 # Preserve original matching texels exactly, and use the exact prior orange→dye
 # palette for newly introduced paint texels (e.g. lid).
 same=mask&oldmask&np.all(base==oldbase,axis=2)
 om=oldmask&(oldbase[:,:,3]>0)
 oldpix=oldbase[om];newpix=base[mask];colors,inv=np.unique(newpix,axis=0,return_inverse=True)
 oldcolors,oi=np.unique(oldpix,axis=0,return_inverse=True)
 nearest=np.argmin(((colors[:,None,:].astype(np.int32)-oldcolors[None,:,:].astype(np.int32))**2).sum(axis=2),axis=1)
 for f in old.namelist():
  if not f.startswith('dyes/') or not f.endswith('.png'):continue
  dyed=read_atlas(old,f);dp=dyed[om];palette=np.array([np.median(dp[oi==i],axis=0) for i in range(len(oldcolors))],dtype=np.uint8)
  result=base.copy();result[mask]=palette[nearest][inv];result[same]=dyed[same]
  output(result,Path(f).stem+'_frostline_6x6','frostline_dye_'+Path(f).name)
print('Imported',len(groups),'groups and authored light masks')
