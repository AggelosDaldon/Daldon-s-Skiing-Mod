from pathlib import Path
import zipfile,json,io
import numpy as np
from PIL import Image
from model_icons import bbfaces,scene,atlas,save,NAMES
z=zipfile.ZipFile('/workspace/scratch/ddcadeed84b3/upload/NORDCREST_Expedition_V3_Unified_Pickup_Tent(1).zip')
a=Path('src/main/resources/assets/daldonsskiing')
for feature,root,modelname in [('roof_tent','01_roof_tents/pickup','pickup_tent_travel.bbmodel'),('camper','04_NORDCREST_camper','NORDCREST_camper_travel.bbmodel')]:
 model=json.loads(z.read(root+'/'+modelname))
 groups={g.get('name') for g in model['outliner'] if isinstance(g,dict)}
 ignored={g for g in groups if g and ('beacon' in g or 'reverse_camera' in g)}
 faces=bbfaces(model,ignored=ignored)
 for c in [None]+NAMES:
  item='expedition_attachment_'+feature+('_'+c if c else '')
  tex=atlas(model) if c is None else np.array(Image.open(io.BytesIO(z.read(root+'/dyes/'+c+'.png'))).convert('RGBA'))
  save(scene(faces,tex)(),item)
  (a/'models/item'/f'{item}.json').write_text(json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/'+item}}))
for lang in ['en_us','el_gr']:
 path=a/'lang'/f'{lang}.json';d=json.loads(path.read_text())
 for feature,label in [('roof_tent','Expedition roof tent'),('camper','Expedition camper')]:
  for c in NAMES:d['item.daldonsskiing.expedition_attachment_'+feature+'_'+c]=c.replace('_',' ').title()+' '+label
 path.write_text(json.dumps(d,ensure_ascii=False,indent=2)+'\n')
