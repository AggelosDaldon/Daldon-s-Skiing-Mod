"""Import the supplied Frostline geometry with its authored UVs and articulated groups."""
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
for f in ['atlas.png']+[n for n in z.namelist() if n.startswith('dyes/') and n.endswith('.png')]:
 name='frostline_6x6' if f=='atlas.png' else Path(f).stem+'_frostline_6x6'
 img=Image.open(io.BytesIO(z.read(f))).convert('RGBA')
 img.save(out/('frostline_atlas.png' if f=='atlas.png' else 'frostline_dye_'+Path(f).name),optimize=True)
 save(scene(faces,np.array(img),cam=(1.25,1.05,-1.7))(),name)
 (out.parent/'models/item'/f'{name}.json').write_text(json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/'+name}}))
print('Imported',len(groups),'groups')
