import json,struct,random,math
from pathlib import Path
from PIL import Image,ImageDraw
R=Path('skiing/src/main/resources'); A=R/'assets/daldonsskiing'
def dump(p,v):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(v,indent=2))
def pixel(p,base,size=16,alpha=255):
 random.seed(41);im=Image.new('RGBA',(size,size));im.putdata([tuple(max(0,min(255,c+random.choice([-8,-4,0,0,3,7]))) for c in base)+(alpha,) for _ in range(size*size)]);p.parent.mkdir(parents=True,exist_ok=True);im.save(p)
# cabin: deliberately separated geometric parts, no overlapping decorative faces
B={}
def face(m,d,pts,n):
 for pos,uv in zip(pts,[(0,1),(0,0),(1,0),(1,1)]):B.setdefault((m,d),[]).append((*pos,*n,*uv))
def box(x,y,z,X,Y,Z,m,d=0):
 pts=[(x,y,z),(X,y,z),(X,Y,z),(x,Y,z),(x,y,Z),(X,y,Z),(X,Y,Z),(x,Y,Z)]
 for ids,n in [([0,3,2,1],(0,0,-1)),([4,5,6,7],(0,0,1)),([0,4,7,3],(-1,0,0)),([1,2,6,5],(1,0,0)),([0,1,5,4],(0,-1,0)),([3,7,6,2],(0,1,0))]:face(m,d,[pts[i] for i in ids],n)
box(-1.25,0,-1.25,1.25,.24,1.25,0)
box(-1.24,.24,-1.24,1.24,.27,1.24,1)
box(-1.25,2.24,-1.25,1.25,2.43,1.25,5)
box(-.98,2.43,-.98,.98,2.51,.98,7)
for x in [-1.25,1.13]:
 for z in [-1.25,1.13]:box(x,.27,z,x+.12,2.24,z+.12,5)
# sides and rear: panels, sill, single glass surface, thin upper crossbar
for side in [-1,1]:
 x=side*1.19
 box(x-.06,.27,-1.13,x+.06,.86,1.13,2)
 box(x-.06,.86,-1.13,x+.06,.94,1.13,7)
 box(x-.04,2.12,-1.13,x+.04,2.24,1.13,5)
 face(6,0,[(x,.94,-1.13),(x,2.12,-1.13),(x,2.12,1.13),(x,.94,1.13)],(side,0,0))
 box(x-.055,.94,-.045,x+.055,2.12,.045,5)
box(-1.13,.27,1.13,1.13,.86,1.25,2)
box(-1.13,.86,1.13,1.13,.94,1.25,7)
face(6,0,[(-1.13,.94,1.19),(-1.13,2.12,1.19),(1.13,2.12,1.19),(1.13,.94,1.19)],(0,0,1))
box(-1.13,2.12,1.13,1.13,2.24,1.25,5)
# front fixed quarter panels and sliding leaves, set back from wall by .07
for s in [-1,1]:
 a,b=sorted((s*.72,s*1.13))
 box(a,.27,-1.25,b,.86,-1.13,2)
 box(a,.86,-1.25,b,.94,-1.13,7)
 face(6,0,[(a,.94,-1.19),(a,2.12,-1.19),(b,2.12,-1.19),(b,.94,-1.19)],(0,0,-1))
 a,b=sorted((s*.02,s*.71))
 box(a,.27,-1.10,b,.86,-1.04,2,s)
 box(a,.86,-1.10,b,.94,-1.04,7,s)
 for x in [a,b-.05]:box(x,.94,-1.10,x+.05,2.12,-1.04,5,s)
 face(6,s,[(a+.05,.94,-1.07),(a+.05,2.12,-1.07),(b-.05,2.12,-1.07),(b-.05,.94,-1.07)],(0,0,-1))
box(-1.13,2.12,-1.25,1.13,2.24,-1.13,5)
box(-.28,2.18,-.34,.28,2.239,.34,12)
box(-.12,2.51,-.14,.12,3.10,.14,7)
box(-.36,3.10,-.18,.36,3.25,.18,5)
box(-.25,3.25,-.11,.25,3.38,.11,7)
for m,col in {0:(55,62,65),1:(78,83,81),2:(131,49,35),5:(51,62,66),7:(155,162,157),12:(237,219,155)}.items():pixel(A/f'textures/entity/cable/m{m}.png',col)
im=Image.new('RGBA',(16,16),(181,215,225,26));d=ImageDraw.Draw(im);d.line((2,12,10,4),fill=(227,244,249,85),width=1);d.line((3,14,7,10),fill=(220,242,250,42),width=1);im.save(A/'textures/entity/cable/m6.png')
with (A/'models/entity/cable_cabin.bin').open('wb') as f:
 f.write(struct.pack('>i',len(B)))
 for (m,d),v in sorted(B.items(),key=lambda x:x[0][0]==6):
  f.write(struct.pack('>iii',m,d,len(v)))
  for row in v:f.write(struct.pack('>8f',*row))
# clean console texture palette with deliberately separated control geometry
for name,col in [('console_case',(94,105,109)),('console_trim',(66,75,78)),('console_glass',(37,65,58)),('console_yellow',(207,165,68)),('console_red',(162,54,46)),('console_green',(69,146,91))]:pixel(A/f'textures/block/{name}.png',col)
def element(a,b,t): return {'from':a,'to':b,'faces':{f:{'texture':'#'+t} for f in ('north','south','east','west','up','down')}}
textures={k:'daldonsskiing:block/console_'+k for k in ['case','trim','glass','yellow','red','green']};textures['particle']='#case'
es=[element([0,0,0],[16,8,16],'case'),element([1,8,1],[15,9,15],'trim'),element([1,9,8],[15,15,15],'case'),element([2,10,7.8],[14,14,8],'glass'),element([2,9,2],[5,10,5],'red'),element([7,9,2],[10,10,5],'green'),element([12,9,3],[14,10,5],'trim'),element([12.5,10,3.5],[13.5,13,4.5],'yellow')]
dump(A/'models/block/cable_controller.json',{'textures':textures,'elements':es})
dump(A/'models/block/cable_display.json',{'textures':textures,'elements':[element([0,0,0],[16,16,16],'trim'),element([1,1,0],[15,15,.1],'glass'),element([1,1,15.9],[15,15,16],'glass')]})
bs=json.loads((A/'blockstates/cable_controller.json').read_text());dump(A/'blockstates/cable_display.json',json.loads(json.dumps(bs).replace('cable_controller','cable_display')))
dump(A/'models/item/cable_display.json',{'parent':'daldonsskiing:block/cable_display'})
D=R/'data/daldonsskiing';dump(D/'recipes/cable_display.json',{'type':'minecraft:crafting_shaped','pattern':['III','GCG','III'],'key':{'I':{'item':'minecraft:iron_ingot'},'G':{'item':'minecraft:glass_pane'},'C':{'item':'minecraft:redstone'}},'result':{'item':'daldonsskiing:cable_display'}})
dump(D/'loot_tables/blocks/cable_display.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'daldonsskiing:cable_display'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
for f in (A/'lang').glob('*.json'):
 d=json.loads(f.read_text());d['block.daldonsskiing.cable_display']='Cable Status Display';dump(f,d)
# patterned alpine atlas, neutral for dye tint
im=Image.new('RGBA',(64,64),(211,216,215,255));d=ImageDraw.Draw(im)
for y in range(64):
 for x in range(64):
  v=215+((x*13+y*7)%7)-3
  if (y+x//2)%19 in (0,1,2,3):v=104
  elif (y+x//2)%19 in (4,5):v=248
  im.putpixel((x,y),(v,v,v,255))
im.save(A/'textures/entity/alpine.png')
# separate binding and pole metal texture
pixel(A/'textures/entity/alpine_hardware.png',(116,122,128),64)
