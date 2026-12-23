from pathlib import Path
import base64,zipfile,io,json,random
from PIL import Image,ImageDraw
A=Path('src/main/resources/assets/daldonsskiing')
T=A/'textures/entity'
def panel(name,base,edge=8):
 im=Image.new('RGBA',(16,16));r=random.Random(name)
 for y in range(16):
  for x in range(16):
   v=(2 if (x+y)%7==0 else 0)+int((8-y)/5)+r.choice([-2,-1,0,1,2])
   if y==0:v+=edge
   if y==15:v-=edge
   im.putpixel((x,y),tuple(max(0,min(255,c+v)) for c in base)+(255,))
 im.save(T/f'utility_{name}.png')
panel('steel',(188,191,194),12);panel('paint',(227,228,228),8);panel('rubber',(135,139,142),7);panel('lamp',(255,245,206),12);panel('amber',(255,153,42),18)
im=Image.new('RGBA',(16,16),(183,214,224,18));d=ImageDraw.Draw(im);d.line((0,0,15,0),fill=(211,232,238,70));d.line((0,0,0,15),fill=(211,232,238,65));d.line((2,12,12,2),fill=(222,238,243,42));im.save(T/'utility_glass.png')
# matching metallic vendor and console texture
B=A/'textures/block';B.mkdir(exist_ok=True)
def metal(name,base,front=False):
 im=Image.new('RGB',(16,16),base);d=ImageDraw.Draw(im)
 d.rectangle((0,0,15,15),outline=tuple(max(0,x-30) for x in base))
 d.line((1,1,14,1),fill=tuple(min(255,x+22) for x in base))
 for x,y in [(2,2),(13,2),(2,13),(13,13)]:d.point((x,y),fill=(55,62,66));d.point((x,y-1),fill=(202,208,210))
 if front:
  d.rectangle((3,3,12,8),fill=(43,55,59));d.rectangle((4,4,11,7),fill=(105,143,148));d.line((4,7,11,7),fill=(62,94,97));d.rectangle((3,10,7,12),fill=(58,72,76));d.rectangle((9,10,12,12),fill=(126,151,134))
 im.save(B/f'{name}.png')
metal('vendor_front',(128,137,141),True);metal('vendor_side',(116,126,133));metal('controller_panel',(95,106,112))
# modify console textures explicitly replacing blue look
p=A/'models/block/cable_controller.json';j=json.loads(p.read_text());print('controller texture keys',j.get('textures'))
for k,v in j['textures'].items():
 if 'blue' in v or 'lapis' in v or 'screen' in k:j['textures'][k]='daldonsskiing:block/controller_panel'
 if k in ('base','body','metal'):j['textures'][k]='daldonsskiing:block/vendor_side'
p.write_text(json.dumps(j))
# vendor model, blockstate, recipe, loot
def write(p,data):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(data))
write(A/'blockstates/ski_vendor.json',{'variants':{'':{'model':'daldonsskiing:block/ski_vendor'}}})
write(A/'models/block/ski_vendor.json',{'parent':'minecraft:block/cube','textures':{'particle':'daldonsskiing:block/vendor_side','north':'daldonsskiing:block/vendor_front','south':'daldonsskiing:block/vendor_side','east':'daldonsskiing:block/vendor_side','west':'daldonsskiing:block/vendor_side','up':'daldonsskiing:block/vendor_side','down':'daldonsskiing:block/vendor_side'}})
write(A/'models/item/ski_vendor.json',{'parent':'daldonsskiing:block/ski_vendor'})
data=Path('src/main/resources/data/daldonsskiing')
write(data/'recipes/ski_vendor.json',{'type':'minecraft:crafting_shaped','pattern':['III','IRI','ICI'],'key':{'I':{'item':'minecraft:iron_ingot'},'R':{'item':'minecraft:redstone'},'C':{'item':'minecraft:chest'}},'result':{'item':'daldonsskiing:ski_vendor'}})
write(data/'loot_tables/blocks/ski_vendor.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'daldonsskiing:ski_vendor'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
p=A/'lang/en_us.json';lang=json.loads(p.read_text());lang['block.daldonsskiing.ski_vendor']='Ski Resort Vendor';p.write_text(json.dumps(lang,indent=2))
