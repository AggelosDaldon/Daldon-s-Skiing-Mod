"""Refine the original slim iron/rubber ski pole, retaining its familiar silhouette."""
from model_icons import *
from PIL import Image,ImageDraw
import json
I=A/'models/item/ski_pole.json'
old=json.load(open(I));faces=['north','south','east','west','up','down']
def cub(lo,hi,tx):return {'from':lo,'to':hi,'faces':{f:{'texture':'#'+tx} for f in faces}}
old['elements']=[
 cub([7.675,1.0,7.675],[8.325,13.4,8.325],'metal'),
 cub([7.50,.25,7.50],[8.50,1.2,8.50],'tip'),
 cub([7.30,1.95,6.80],[8.70,2.38,9.20],'tip'),
 cub([6.80,1.95,7.30],[7.30,2.38,8.70],'tip'),
 cub([8.70,1.95,7.30],[9.20,2.38,8.70],'tip'),
 cub([7.30,2.38,7.30],[8.70,2.98,8.70],'grip'),
 cub([7.40,12.75,7.40],[8.60,13.25,8.60],'tip'),
 cub([7.20,13.25,7.20],[8.80,16.75,8.80],'grip'),
 cub([7.06,16.75,7.06],[8.94,17.12,8.94],'tip'),
 cub([7.35,15.2,8.8],[8.65,15.55,9.65],'tip'),
 cub([7.35,15.55,9.28],[7.70,16.62,9.65],'tip'),
 cub([8.30,15.55,9.28],[8.65,16.62,9.65],'tip'),
 cub([7.35,16.62,9.28],[8.65,16.92,9.65],'tip')
]
# Slightly textured metal instead of an iron block edge stretched along the whole pole.
old['textures']['metal']='daldonsskiing:block/rack_metal'
old['display']['fixed']={'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]}
I.write_text(json.dumps(old,indent=2)+'\n')
# Inventory shows the pair, held/rack model remains the original single pole.
colors={'metal':(164,176,183),'grip':(72,79,84),'tip':(28,32,35)}
atlas=Image.new('RGBA',(96,32))
for j,(_,c) in enumerate(colors.items()):
 im=Image.new('RGBA',(32,32),(*c,255));d=ImageDraw.Draw(im);d.line((0,0,31,0),fill=tuple(min(255,v+18) for v in c));atlas.paste(im,(j*32,0))
fs=[]
for offset in (-1.9,1.9):
 for e in old['elements']:
  pts=cube(e['from'],e['to']);pts[:,0]+=offset
  tx=e['faces']['north']['texture'][1:];j=list(colors).index(tx)
  uv=np.array([[j*32,0],[j*32+31,0],[j*32+31,31],[j*32,31]],float)
  for _,(idx,n) in FACES.items():fs.append((pts[idx],n,uv,False,None))
save(scene(fs,np.array(atlas),cam=(1.15,.85,-1.55))(),'ski_pole')
print('Updated ski pole and pair icon')
