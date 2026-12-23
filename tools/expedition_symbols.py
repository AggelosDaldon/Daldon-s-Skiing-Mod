"""Original, text-free expedition symbols and cockpit pictograms."""
from PIL import Image,ImageDraw
from pathlib import Path
import math,json,numpy as np
root=Path('src/main/resources/assets/daldonsskiing/expedition')
W=128;H=64
tiles=Image.new('RGBA',(W*4,H*4))
white=(255,255,255,255)
def tile(id,fn):
 im=Image.new('RGBA',(W,H));d=ImageDraw.Draw(im);fn(d);tiles.paste(im,((id%4)*W,(id//4)*H))
def poly(d,pts):d.polygon(pts,fill=white)
def line(d,pts,w=4):d.line(pts,fill=white,width=w,joint='curve')
def mountain(d):
 poly(d,[(13,52),(48,10),(70,35),(86,17),(115,52)])
 d.polygon([(43,23),(48,10),(57,21),(51,21),(48,27)],fill=(0,0,0,0))
 d.polygon([(80,25),(86,17),(94,26),(87,23),(84,29)],fill=(0,0,0,0))
def snow(d):
 for a in range(0,360,60):
  a=math.radians(a);x,y=64+25*math.cos(a),32+25*math.sin(a);line(d,[(64,32),(x,y)],4)
  for b in (-.6,.6):
   line(d,[(64+17*math.cos(a),32+17*math.sin(a)),(64+17*math.cos(a)-10*math.cos(a+b),32+17*math.sin(a)-10*math.sin(a+b))],3)
def compass(d):
 d.ellipse((38,6,90,58),outline=white,width=3)
 poly(d,[(64,2),(71,25),(95,32),(71,39),(64,62),(57,39),(33,32),(57,25)])
 d.ellipse((60,28,68,36),fill=(0,0,0,0))
def tree(d,x,y,scale=1):
 pts=[(x,y),(x-10*scale,y+15*scale),(x-5*scale,y+15*scale),(x-13*scale,y+26*scale),(x-5*scale,y+26*scale),(x-16*scale,y+40*scale),(x+16*scale,y+40*scale),(x+5*scale,y+26*scale),(x+13*scale,y+26*scale),(x+5*scale,y+15*scale),(x+10*scale,y+15*scale)]
 poly(d,pts);d.rectangle((x-2*scale,y+39*scale,x+2*scale,y+46*scale),fill=white)
def forest(d):
 tree(d,34,13,.8);tree(d,64,5,1.15);tree(d,94,13,.8)
def rescue(d):
 d.rounded_rectangle((38,6,90,58),radius=8,outline=white,width=3)
 poly(d,[(57,15),(71,15),(71,25),(81,25),(81,39),(71,39),(71,49),(57,49),(57,39),(47,39),(47,25),(57,25)])
def paw(d):
 for x,y,r in [(44,21,6),(57,14,7),(71,14,7),(84,21,6)]:d.ellipse((x-r,y-r,x+r,y+r),fill=white)
 poly(d,[(44,47),(47,37),(57,28),(71,28),(81,37),(84,47),(77,54),(64,50),(51,54)])
def antlers(d):
 poly(d,[(55,23),(64,28),(73,23),(78,35),(72,49),(64,56),(56,49),(50,35)])
 for q in (-1,1):
  line(d,[(64+q*9,28),(64+q*17,17),(64+q*20,3)],4)
  line(d,[(64+q*17,17),(64+q*28,12),(64+q*33,3)],4)
  line(d,[(64+q*25,13),(64+q*22,4)],3)
def wolf(d):
 poly(d,[(34,6),(52,19),(64,14),(76,19),(94,6),(90,33),(83,45),(64,58),(45,45),(38,33)])
 poly2=[(44,23),(56,29),(53,33),(46,30)];d.polygon(poly2,fill=(0,0,0,0));d.polygon([(128-x,y) for x,y in poly2],fill=(0,0,0,0))
 d.polygon([(59,43),(69,43),(64,49)],fill=(0,0,0,0))
def chevrons(d):
 for x in (13,43,73):poly(d,[(x,13),(x+15,13),(x+40,32),(x+15,51),(x,51),(x+25,32)])
def stripes(d):
 for x in (23,44,65,86):poly(d,[(x,8),(x+11,8),(x-7,56),(x-18,56)])
def badge(d):
 line(d,[(64,3),(100,17),(96,41),(80,55),(64,61),(48,55),(32,41),(28,17),(64,3)],4)
 poly(d,[(37,40),(54,20),(65,33),(75,21),(92,40)])
 line(d,[(48,47),(80,47)],3)
def alpine(d):
 line(d,[(16,48),(42,17),(59,34),(81,9),(112,48)],5);d.ellipse((19,10,27,18),fill=white);line(d,[(26,54),(102,54)],3)
def trail(d):
 line(d,[(14,49),(32,26),(48,45),(64,14),(78,37),(98,21),(116,49)],5)
def ice(d):
 for x,y in [(47,32),(81,32)]:
  poly(d,[(x,y-24),(x+12,y),(x,y+24),(x-12,y)])
  d.polygon([(x,y-15),(x+6,y),(x,y+9),(x-4,y)],fill=(0,0,0,0))
for i,fn in enumerate([mountain,snow,compass,forest,rescue,paw,antlers,wolf,chevrons,stripes,badge,alpine,trail,ice],1):tile(i,fn)
tiles.save(root/'livery_symbols.png')
# Controls: separate 16x16 monochrome pictograms with dark backing, printed label beside switches.
icons=Image.new('RGBA',(16*8,16))
for i in range(6):
 im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
 d.rounded_rectangle((0,0,15,15),radius=2,fill=(31,38,43,255))
 c=(220,233,238,255)
 if i==0: # headlight
  d.ellipse((2,4,8,12),outline=c,width=2)
  for y in (5,8,11):d.line((9,y,14,y),fill=c,width=1)
 elif i in (1,2): # roof flood / rear flood
  d.rectangle((3,3,12,7),outline=c,width=1)
  for x in (4,8,12):d.line((x,9,x+(0 if i==1 else -2),14),fill=c,width=1)
 elif i==3: # beacon
  d.rectangle((5,7,10,12),fill=(255,160,50,255));d.line((3,13,12,13),fill=c,width=1)
  for a in [(1,5,3,6),(12,6,14,5),(8,1,8,4),(3,2,5,4),(11,4,13,2)]:d.line(a,fill=c,width=1)
 elif i==4: # plow
  d.line((2,11,5,6,13,5),fill=c,width=2);d.line((5,10,13,10),fill=c,width=2)
  d.line((8,2,8,6),fill=c,width=1);d.line((6,4,8,6,10,4),fill=c,width=1)
 else: # cabin
  d.rectangle((3,3,12,6),outline=c,width=1)
  for x in (4,8,12):d.line((x,8,x,13),fill=c,width=1)
 icons.paste(im,(i*16,0))
icons.save(root/'switch_symbols.png')
# Restore previous beacon atlas, saturate orange glazing and make one face of the
# older rotor reflector bright while its reverse is dark (visible rotation).
m=json.load(open('../upload/Black_Expedition_Pickup_V2.5_1to1 (1).bbmodel'))
import io,base64
a=np.array(Image.open(io.BytesIO(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))).convert('RGBA'))
glow=np.zeros_like(a)
for e in m['elements']:
 if not ('beacon_lens' in e['name'] or e['name']=='beacon_rotor_reflector'):continue
 for face,fd in e['faces'].items():
  if fd.get('texture') is None:continue
  x,y,X,Y=map(int,fd['uv']);x,X=sorted((x,X));y,Y=sorted((y,Y));q=a[y:Y,x:X]
  if 'lens' in e['name']:
   q[:,:,0]=255;q[:,:,1]=np.clip(q[:,:,1].astype(float)*.62,0,255);q[:,:,2]=np.minimum(q[:,:,2],22)
   q[:,:,3]=(q[:,:,3].astype(float)*.80).astype('uint8')
   glow[y:Y,x:X]=[255,139,15,110]
  elif face=='north':
   q[:,:,:3]=[255,226,147]
  elif face=='up':
   q[:,:,:3]=[171,129,66]
  else:
   q[:,:,:3]=[88,78,62]
Image.fromarray(a).save(root/'beacon_legacy_atlas.png',optimize=True)
Image.fromarray(glow).save(root/'beacon_legacy_glow.png',optimize=True)
print('14 original symbol decals, six switch pictograms and orange beacon atlases generated')
