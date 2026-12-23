"""Slim, solid ski poles with explicit opaque textures and symmetric hand poses."""
from model_icons import *
from PIL import Image,ImageDraw
import json
I=A/'models/item/ski_pole.json'
old=json.load(open(I));faces=['north','south','east','west','up','down']
def cub(lo,hi,tx,omit=()):
 # Explicit bounded UVs prevent stretched sampling outside the tiny pole texture.
 return {'from':lo,'to':hi,'faces':{f:{'texture':'#'+tx,'uv':[0,0,16,16]} for f in faces if f not in omit}}
old['elements']=[
 cub([7.70,.95,7.70],[8.30,12.25,8.30],'metal'),
 cub([7.60,.30,7.60],[8.40,.95,8.40],'tip'),
 # Broad, flat basket with stepped clipped corners (no overlapping faces).
 cub([6.85,1.93,7.27],[9.15,2.25,8.73],'tip'),
 cub([7.27,1.93,6.85],[8.73,2.25,7.27],'tip',('south',)),
 cub([7.27,1.93,8.73],[8.73,2.25,9.15],'tip',('north',)),
 cub([7.38,2.25,7.38],[8.62,2.69,8.62],'tip'),
 cub([7.36,11.80,7.36],[8.64,12.25,8.64],'tip'),
 # One uninterrupted rubber grip, no loose strap or floating plates.
 cub([7.20,12.25,7.20],[8.80,15.25,8.80],'grip'),
 cub([7.12,15.25,7.12],[8.88,15.60,8.88],'tip')
]
# Make the visible geometry entirely opaque and local to this item.
for key in ('metal','grip','tip'):old['textures'][key]='daldonsskiing:item/pole_'+key
old['textures']['particle']='#grip'
for hand in ('righthand','lefthand'):
 old['display']['firstperson_'+hand]={'rotation':[-8,0,-12],'translation':[0,-3.3,0],'scale':[.77,.77,.77]}
 old['display']['thirdperson_'+hand]={'rotation':[0,0,0],'translation':[0,-5.7,0],'scale':[1.16,1.16,1.16]}
old['display']['fixed']={'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]}
I.write_text(json.dumps(old,indent=2)+'\n')
# Pixel textures with a longitudinal metal edge and grooved rubber grip.
colors={'metal':(160,172,181),'grip':(55,61,65),'tip':(29,34,37)}
atlas=Image.new('RGBA',(96,32))
for j,(key,c) in enumerate(colors.items()):
 im=Image.new('RGBA',(16,16),(*c,255));d=ImageDraw.Draw(im)
 if key=='metal':
  d.rectangle((1,0,3,15),fill=(191,201,207,255));d.rectangle((12,0,15,15),fill=(117,131,140,255))
 elif key=='grip':
  for y in (3,7,11,15):d.line((0,y,15,y),fill=(36,41,44,255))
  d.rectangle((0,0,1,15),fill=(70,76,80,255))
 else:
  d.line((0,0,15,0),fill=(51,57,61,255))
 im.save(A/'textures/item'/('pole_'+key+'.png'))
 atlas.paste(im.resize((32,32),Image.Resampling.NEAREST),(j*32,0))
fs=[]
for offset in (-1.9,1.9):
 for e in old['elements']:
  pts=cube(e['from'],e['to']);pts[:,0]+=offset
  tx=next(iter(e['faces'].values()))['texture'][1:];j=list(colors).index(tx)
  uv=np.array([[j*32,0],[j*32+31,0],[j*32+31,31],[j*32,31]],float)
  for face,(idx,n) in FACES.items():
   if face in e['faces']:fs.append((pts[idx],n,uv,False,None))
save(scene(fs,np.array(atlas),cam=(1.15,.85,-1.55))(),'ski_pole')
print('Solid pole with a continuous grip and paired inventory icon')
