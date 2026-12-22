from pathlib import Path
from PIL import Image,ImageDraw
import json,struct,math
R=Path('skiing/src/main/resources');A=R/'assets/daldonsskiing'
def dump(f,d):f.parent.mkdir(parents=True,exist_ok=True);f.write_text(json.dumps(d,indent=2))
B={}
def height(y):
 if y<=.27:return y
 if y<=2.56:return .27+(y-.27)*1.12
 return 2.8348+(y-2.56)*(3.375-2.8348)/.815
def face(m,d,pts,n):
 # material is subtly shaded, with no arbitrary stretching of pixel details
 for pos,uv in zip(pts,[(0,1),(0,0),(1,0),(1,1)]):B.setdefault((m,d),[]).append((pos[0],height(pos[1]),pos[2],*n,*uv))
def box(x,y,z,X,Y,Z,m,d=0):
 pts=[(x,y,z),(X,y,z),(X,Y,z),(x,Y,z),(x,y,Z),(X,y,Z),(X,Y,Z),(x,Y,Z)]
 for ids,n in [([0,3,2,1],(0,0,-1)),([4,5,6,7],(0,0,1)),([0,4,7,3],(-1,0,0)),([1,2,6,5],(1,0,0)),([0,1,5,4],(0,-1,0)),([3,7,6,2],(0,1,0))]:face(m,d,[pts[i] for i in ids],n)
# original mid-century alpine gondola, smooth painted metal, crisp cream trim, robust roof
box(-1.22,0,-1.22,1.22,.19,1.22,0)
box(-1.18,.19,-1.18,1.18,.27,1.18,1)
box(-1.25,2.18,-1.25,1.25,2.44,1.25,7)
box(-1.11,2.44,-1.11,1.11,2.52,1.11,2)
box(-.82,2.52,-.82,.82,2.56,.82,7)
for x in [-1.22,1.12]:
 for z in [-1.22,1.12]:box(x,.27,z,x+.10,2.18,z+.10,7)
# each wall is divided into painted panels, a cream belt and clear glazing
for s in [-1,1]:
 x=s*1.17
 box(x-.05,.27,-1.12,x+.05,.43,1.12,2)
 box(x-.05,.43,-1.12,x+.05,.86,1.12,3)
 box(x-.05,.86,-1.12,x+.05,.96,1.12,7)
 box(x-.05,2.06,-1.12,x+.05,2.18,1.12,2)
 box(x-.04,.96,-.035,x+.04,2.06,.035,7)
 for a,b in [(-1.12,-.035),(.035,1.12)]:
  face(6,0,[(x,.96,a),(x,2.06,a),(x,2.06,b),(x,.96,b)],(s,0,0))
for a,b in [(-1.12,1.12)]:
 box(a,.27,1.12,b,.43,1.22,2);box(a,.43,1.12,b,.86,1.22,3);box(a,.86,1.12,b,.96,1.22,7)
 box(a,2.06,1.12,b,2.18,1.22,2);box(-.035,.96,1.12,.035,2.06,1.22,7)
 for c,d in [(-1.12,-.035),(.035,1.12)]:face(6,0,[(c,.96,1.17),(c,2.06,1.17),(d,2.06,1.17),(d,.96,1.17)],(0,0,1))
for side in [-1,1]:
 a,b=sorted((side*.72,side*1.12))
 box(a,.27,-1.22,b,.43,-1.12,2);box(a,.43,-1.22,b,.86,-1.12,3);box(a,.86,-1.22,b,.96,-1.12,7)
 face(6,0,[(a,.96,-1.17),(a,2.06,-1.17),(b,2.06,-1.17),(b,.96,-1.17)],(0,0,-1))
 a,b=sorted((side*.018,side*.71))
 # recessed sliding leaf, no coincident geometry with the fixed window
 box(a,.27,-1.09,b,.43,-1.03,2,side);box(a,.43,-1.09,b,.86,-1.03,3,side);box(a,.86,-1.09,b,.96,-1.03,7,side)
 for x in [a,b-.055]:box(x,.96,-1.09,x+.055,2.06,-1.03,7,side)
 face(6,side,[(a+.055,.96,-1.06),(a+.055,2.06,-1.06),(b-.055,2.06,-1.06),(b-.055,.96,-1.06)],(0,0,-1))
 box(a,2.06,-1.09,b,2.18,-1.03,2,side)
 x=side*.09;box(x-.022,.72,-1.115,x+.022,.82,-1.09,5,side)
box(-1.12,2.06,-1.22,1.12,2.18,-1.12,2)
# suspension with solid linkage and visible ceiling lamp
box(-.34,2.56,-.21,.34,2.68,.21,5);box(-.105,2.68,-.105,.105,3.10,.105,5)
box(-.32,3.03,-.12,.32,3.15,.12,5)
# eight-sided grooved rollers on steel axle, aligned along cable
for z in (-.20,.20):
 for x,X,r,mat in [(-.225,-.12,.21,5),(-.12,.12,.15,0),(.12,.225,.21,5)]:
  for i in range(8):
   a=i*math.pi/4;b=(i+1)*math.pi/4
   y1=3.22+r*math.cos(a);y2=3.22+r*math.cos(b);z1=z+r*math.sin(a);z2=z+r*math.sin(b)
   face(mat,0,[(x,y1,z1),(X,y1,z1),(X,y2,z2),(x,y2,z2)],(0,math.cos((a+b)/2),math.sin((a+b)/2)))
   for xx,n in [(x,-1),(X,1)]:face(mat,0,[(xx,3.22,z),(xx,y1,z1),(xx,y2,z2),(xx,3.22,z)],(n,0,0))
 box(-.27,3.18,z-.04,.27,3.26,z+.04,7)
box(-.29,2.13,-.30,.29,2.18,.30,12)
# palette surface is quiet, small tonal gradient instead of random noise
def enamel(path,base,alpha=255,n=32):
 im=Image.new("RGBA",(n,n));pix=im.load()
 for y in range(n):
  for x in range(n):
   # intentionally near-flat smooth paint, low contrast
   v=round(4*(.5-y/(n-1))) 
   pix[x,y]=tuple(max(0,min(255,c+v)) for c in base)+(alpha,)
 path.parent.mkdir(parents=True,exist_ok=True);im.save(path)
for m,col in {0:(53,59,61),1:(89,91,88),2:(124,30,29),3:(175,45,38),5:(90,97,103),7:(136,143,145),12:(249,230,173)}.items():enamel(A/f'textures/entity/cable/m{m}.png',col)
im=Image.open(A/'textures/entity/cable/m3.png');d=ImageDraw.Draw(im)
d.line((0,0,31,0),fill=(191,62,54));d.line((0,31,31,31),fill=(131,32,28));d.line((31,1,31,30),fill=(143,34,30))
for x,y in [(2,2),(29,2),(2,29),(29,29)]:
 d.point((x,y),fill=(92,83,78));d.point((x,y-1),fill=(197,161,142))
im.save(A/'textures/entity/cable/m3.png')
im=Image.new('RGBA',(32,32),(207,225,231,20));d=ImageDraw.Draw(im);d.line((1,1,1,30),fill=(234,247,252,95),width=1);d.line((1,1,30,1),fill=(234,247,252,65),width=1);d.line((26,2,30,6),fill=(235,248,255,42),width=1);im.save(A/'textures/entity/cable/m6.png')
with (A/'models/entity/cable_cabin.bin').open('wb') as f:
 f.write(struct.pack('>i',len(B)))
 for (m,d),v in sorted(B.items(),key=lambda x:x[0][0]==6):
  f.write(struct.pack('>iii',m,d,len(v)))
  for row in v:f.write(struct.pack('>8f',*row))
