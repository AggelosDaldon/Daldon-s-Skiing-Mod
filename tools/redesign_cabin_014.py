from pathlib import Path
from PIL import Image,ImageDraw
import json,struct,math
R=Path('skiing/src/main/resources');A=R/'assets/daldonsskiing'
def dump(f,d):f.parent.mkdir(parents=True,exist_ok=True);f.write_text(json.dumps(d,indent=2))
B={}
def face(m,d,pts,n):
 # material is subtly shaded, with no arbitrary stretching of pixel details
 for pos,uv in zip(pts,[(0,1),(0,0),(1,0),(1,1)]):B.setdefault((m,d),[]).append((*pos,*n,*uv))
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
box(-.36,3.10,-.18,.36,3.24,.18,5);box(-.25,3.24,-.11,.25,3.375,.11,7)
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
for m,col in {0:(53,59,61),1:(89,91,88),2:(155,42,37),3:(224,217,194),5:(90,97,103),7:(228,225,209),12:(249,230,173)}.items():enamel(A/f'textures/entity/cable/m{m}.png',col)
im=Image.new('RGBA',(32,32),(207,225,231,20));d=ImageDraw.Draw(im);d.line((1,1,1,30),fill=(234,247,252,95),width=1);d.line((1,1,30,1),fill=(234,247,252,65),width=1);d.line((26,2,30,6),fill=(235,248,255,42),width=1);im.save(A/'textures/entity/cable/m6.png')
with (A/'models/entity/cable_cabin.bin').open('wb') as f:
 f.write(struct.pack('>i',len(B)))
 for (m,d),v in sorted(B.items(),key=lambda x:x[0][0]==6):
  f.write(struct.pack('>iii',m,d,len(v)))
  for row in v:f.write(struct.pack('>8f',*row))
# panel faces not overlapping full cube, clean inset screen with bezel
for name,col in [('console_case',(193,194,183)),('console_trim',(66,73,78)),('console_glass',(20,36,40)),('console_yellow',(217,170,82)),('console_red',(171,53,45)),('console_green',(59,154,99))]:enamel(A/f'textures/block/{name}.png',col,n=16)
def el(a,b,t):return {'from':a,'to':b,'faces':{f:{'texture':'#'+t} for f in ('north','south','east','west','up','down')}}
tx={k:'daldonsskiing:block/console_'+k for k in ['case','trim','glass','yellow','red','green']};tx['particle']='#case'
dump(A/'models/block/cable_display.json',{'textures':tx,'elements':[el([0,0,1],[16,16,15],'case'),el([0,0,0],[16,1,1],'trim'),el([0,15,0],[16,16,1],'trim'),el([0,1,0],[1,15,1],'trim'),el([15,1,0],[16,15,1],'trim'),el([1,1,.25],[15,15,1],'glass'),el([0,0,15],[16,16,16],'trim')]})
dump(A/'models/block/cable_controller.json',{'textures':tx,'elements':[el([0,0,0],[16,8,16],'case'),el([0,8,0],[16,9,16],'trim'),el([1,9,8],[15,15,15],'case'),el([1,9,7],[15,10,8],'trim'),el([1,14,7],[15,15,8],'trim'),el([1,10,7],[2,14,8],'trim'),el([14,10,7],[15,14,8],'trim'),el([2,10,7.25],[14,14,8],'glass'),el([2,9,2],[5,10,5],'red'),el([7,9,2],[10,10,5],'green'),el([12,9,3],[14,10,5],'trim'),el([12.5,10,3.5],[13.5,13,4.5],'yellow')]})
# ski pole: model held by hand, unlike previous attached mesh
pole={'textures':{'metal':'minecraft:block/iron_block','grip':'minecraft:block/gray_concrete','tip':'minecraft:block/black_concrete','particle':'#grip'},'elements':[el([7.5,0,7.5],[8.5,16,8.5],'metal'),el([7,13,7],[9,17,9],'grip'),el([6.5,2,6.5],[9.5,2.5,9.5],'tip'),el([7.4,0,7.4],[8.6,1,8.6],'tip')],'display':{'thirdperson_righthand':{'rotation':[0,0,0],'translation':[0,-6,0],'scale':[1.25,1.25,1.25]},'thirdperson_lefthand':{'rotation':[0,0,0],'translation':[0,-6,0],'scale':[1.25,1.25,1.25]},'firstperson_righthand':{'rotation':[0,0,-15],'translation':[2,-3,0],'scale':[1.2,1.2,1.2]},'firstperson_lefthand':{'rotation':[0,0,15],'translation':[-2,-3,0],'scale':[1.2,1.2,1.2]},'gui':{'rotation':[20,30,-35],'translation':[0,0,0],'scale':[.85,.85,.85]}}}
dump(A/'models/item/ski_pole.json',pole)
dump(R/'data/daldonsskiing/recipes/ski_pole.json',{'type':'minecraft:crafting_shaped','pattern':['L','I','N'],'key':{'L':{'item':'minecraft:leather'},'I':{'item':'minecraft:iron_ingot'},'N':{'item':'minecraft:iron_nugget'}},'result':{'item':'daldonsskiing:ski_pole'}})
for f in (A/'lang').glob('*.json'):
 d=json.loads(f.read_text());d.update({'item.daldonsskiing.ski_pole':'Ski Pole','key.daldonsskiing.drift':'Ski / Snowboard Drift','key.categories.daldonsskiing':"Daldon's Skiing"});dump(f,d)
