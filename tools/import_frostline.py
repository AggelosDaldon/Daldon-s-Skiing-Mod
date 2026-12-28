"""Import the supplied Frostline V3 with corrected lettering UVs and one orange atlas.
Usage: python tools/import_frostline.py new-v3.zip
"""
exec(open('tools/import_nordcrest_upgrade.py').read().split("for model in ['pickup','jeep']:")[0])
data=load('Frostline_6x6_Full_geometry.json')
def label_face(name,face):
 return (name.startswith(('door_lower_','hopper_side_')) and face in ('east','west')) or (name=='lower_front_panel' and face=='north')
groups=collections.defaultdict(list)
for p in data['parts']:
 # The shared vertex ordering mirrors the authored horizontal UV on vertical
 # faces; the Frostline lettering needs its original outward reading direction.
 for f,(u,v,du,dv) in p['faces'].items():
  if label_face(p['name'],f):p['faces'][f]=[u+du,v,-du,dv]
 g=p['group'];mat=2 if p['mat']=='glass' or g.startswith('beacon_lens') else 0
 for quad in vertices(p,np.array(data['groups'][g]),data['width'],data['height']):groups[g,mat].append(quad)
(out/'frostline.mesh.gz').write_bytes(encode([(g,m,np.array(data['groups'][g]),q) for (g,m),q in sorted(groups.items())]))
(out/'frostline_integration.json').write_bytes(z.read('integration.json'))
model=load('Frostline_6x6_Full.bbmodel')
for e in model['elements']:
 for f,info in e['faces'].items():
  if label_face(e['name'],f) and 'uv' in info:
   u,v,U,V=info['uv'];info['uv']=[U,v,u,V]
faces=bbfaces(model,ignored={'hopper_fill_stage_1','hopper_fill_stage_2','hopper_fill_stage_3'})
base=np.array(Image.open(io.BytesIO(z.read('atlas.png'))).convert('RGBA'))
Image.fromarray(base,'RGBA').save(out/'frostline_atlas.png',optimize=True)
# The shared offline icon renderer is a mirrored orthographic projection;
# flip its finished projection to match an actual outside camera.
save(scene(faces,base,cam=(1.25,1.05,-1.7))().transpose(Image.Transpose.FLIP_LEFT_RIGHT),'frostline_6x6')
modeldir=out.parent/'models/item'
modeljson=json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/frostline_6x6'}})
(modeldir/'frostline_6x6.json').write_text(modeljson)
for f in modeldir.glob('*_frostline_6x6.json'):f.write_text(modeljson)
for f in out.glob('frostline_dye_*.png'):f.unlink()
for f in (out.parent/'textures/item').glob('*_frostline_6x6.png'):f.unlink()
glow=np.zeros_like(base)
for p in data['parts']:
 if p['group'].startswith('beacon_lens_'):
  for u,v,w,h in p['faces'].values():glow[v:v+h,u:u+w]=base[v:v+h,u:u+w]
Image.fromarray(glow,'RGBA').save(out/'frostline_beacon_lens_emissive.png',optimize=True)
for name in ['beacons','headlights','markers','roof_lights','rear_lights']:
 (out/f'frostline_{name}_emissive.png').write_bytes(z.read(name+'_emissive.png'))
print('Imported',len(groups),'groups, corrected labels, original orange only')
