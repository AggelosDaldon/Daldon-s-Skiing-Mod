from pathlib import Path
from PIL import Image,ImageDraw
import json,zipfile,base64,io
A=Path('src/main/resources/assets/daldonsskiing')
colors={'white':'efeee6','orange':'db882e','magenta':'bd4fab','light_blue':'539bbf','yellow':'e5c347','lime':'86b446','pink':'d97d9b','gray':'555c65','light_gray':'a4a8a6','cyan':'308b91','purple':'765598','blue':'365992','brown':'835d44','green':'53794c','red':'ae3539','black':'272c32'}
z=zipfile.ZipFile(io.BytesIO(),'w') # use buffer below
buf=io.BytesIO();z=zipfile.ZipFile(buf,'w',zipfile.ZIP_DEFLATED)
def J(path,obj):z.writestr(path,json.dumps(obj,separators=(',',':')))
def P(path,im):
 b=io.BytesIO();im.save(b,format='PNG');z.writestr(path,b.getvalue())
prefix='assets/daldonsskiing/';recipes='data/daldonsskiing/recipes/'
lang=json.loads((A/'lang/en_us.json').read_text())
def recipe(id,pattern,key,count=1):
 J(recipes+id+'.json',{'type':'minecraft:crafting_shaped','pattern':pattern,'key':{k:{'item':v} for k,v in key.items()},'result':{'item':'daldonsskiing:'+id,'count':count}})
def shade(c,v):return tuple(max(0,min(255,n+v)) for n in c)+(255,)
for name,hexval in colors.items():
 c=tuple(bytes.fromhex(hexval));glove=(235,235,224) if sum(c)<320 else (38,45,52)
 for layer in ['layer_1','layer_2','goggles']:
  im=Image.new('RGBA',(64,32));d=ImageDraw.Draw(im)
  # vanilla armor UV layout: head, body, arms, legs, with panel seams
  for x,y,w,h in [(0,0,32,16),(16,16,24,16),(40,16,16,16),(0,16,16,16)]:
   d.rectangle((x,y,x+w-1,y+h-1),fill=shade(c,0))
   for j in range(y,y+h):
    d.line((x,j,x+w-1,j),fill=shade(c,round(10-20*(j-y)/max(1,h-1))))
  d.rectangle((20,20,27,31),fill=shade(c,3));d.line((23,20,23,31),fill=shade(c,-40));d.line((24,20,24,30),fill=shade(c,38))
  for x in [20,26]:d.line((x,25,x+1,25),fill=shade(c,-32))
  d.rectangle((40,27,55,31),fill=shade(glove,0));d.line((40,26,55,26),fill=shade(c,28));d.line((40,22,55,22),fill=shade(glove,-5))
  d.rectangle((0,27,15,31),fill=(43,50,54,255) if layer!='layer_2' else shade(c,-20));d.line((0,25,15,25),fill=shade(c,34))
  d.rectangle((8,13,15,15),fill=shade(c,-28));d.line((0,12,31,12),fill=shade(c,24));d.line((0,9,31,9),fill=shade(c,-13))
  if layer=='goggles':
   d.rectangle((0,9,31,12),fill=(35,39,45,255));d.rectangle((8,9,15,12),fill=(27,44,55,255));d.rectangle((9,10,14,11),fill=(75,137,162,255));d.line((9,10,13,10),fill=(175,215,223,255))
  P(prefix+'textures/models/armor/'+name+'_'+layer+'.png',im)
 for kind in ['cloth','ski_jacket','ski_pants','ski_boots','ski_hat','goggle_hat']:
  id=name+'_'+kind;im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im);b=shade(c,-38);f=shade(c,5);h=shade(c,32)
  if kind=='cloth':d.polygon([(2,5),(11,2),(14,7),(5,13),(2,10)],fill=b);d.polygon([(3,5),(11,3),(13,7),(5,11)],fill=f);d.line((4,5,11,3),fill=h)
  elif kind=='ski_jacket':d.polygon([(4,2),(6,2),(8,4),(10,2),(12,2),(15,6),(13,12),(11,11),(11,14),(4,14),(4,11),(2,12),(0,6)],fill=b);d.rectangle((5,4,10,13),fill=f);d.line((7,4,7,13),fill=h);d.line((8,4,8,13),fill=b);d.rectangle((1,9,3,11),fill=shade(glove,0));d.rectangle((12,9,14,11),fill=shade(glove,0));d.line((4,7,11,7),fill=h)
  elif kind=='ski_pants':d.polygon([(3,2),(12,2),(13,14),(8,14),(7,8),(6,14),(2,14)],fill=b);d.rectangle((4,3,11,6),fill=f);d.rectangle((3,7,5,13),fill=f);d.rectangle((9,7,11,13),fill=f);d.line((3,10,5,10),fill=h);d.line((9,10,11,10),fill=h)
  elif kind=='ski_boots':
   for x in (1,9):d.rectangle((x,3,x+4,11),fill=b);d.rectangle((x+1,4,x+3,10),fill=f);d.rectangle((x,10,x+5,13),fill=(38,43,47,255));d.line((x,7,x+4,7),fill=h)
  else:
   d.polygon([(3,5),(5,2),(10,2),(12,5),(13,12),(2,12)],fill=b);d.rectangle((4,5,11,10),fill=f);d.rectangle((2,11,13,12),fill=h)
   if kind=='goggle_hat':d.rectangle((2,7,13,10),fill=(32,38,43,255));d.rectangle((4,8,11,9),fill=(92,162,188,255))
  P(prefix+'textures/item/'+id+'.png',im);J(prefix+'models/item/'+id+'.json',{'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/'+id}})
  lang['item.daldonsskiing.'+id]=name.replace('_',' ').title()+' '+kind.replace('_',' ').title()
  if kind=='cloth':J(recipes+id+'.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':'minecraft:'+name+'_wool'}],'result':{'item':'daldonsskiing:'+id,'count':9}})
  else:
   patterns={'ski_jacket':['C C','CCC','CCC'],'ski_pants':['CCC','C C','C C'],'ski_boots':['C C','C C'],'ski_hat':['CCC','C C'],'goggle_hat':['CCC','CGC']}
   recipe(id,patterns[kind],{'C':'daldonsskiing:'+name+'_cloth',**({'G':'minecraft:glass_pane'} if kind=='goggle_hat' else {})})
for id,pattern,key in [
 ('cargo_trailer',['ICI','C C','III'],{'I':'minecraft:iron_ingot','C':'minecraft:chest'}),
 ('snow_plow',['III','III',' R '],{'I':'minecraft:iron_ingot','R':'minecraft:redstone'}),
 ('amber_beacon',[' G ','GRG',' I '],{'G':'minecraft:orange_stained_glass','R':'minecraft:redstone','I':'minecraft:iron_ingot'}),
 ('attachment_tool',['I I',' II',' S '],{'I':'minecraft:iron_ingot','S':'minecraft:stick'}),
 ('snowball_launcher',['III','SDI','  I'],{'I':'minecraft:iron_ingot','S':'minecraft:snowball','D':'minecraft:dispenser'})]:
 recipe(id,pattern,key);lang['item.daldonsskiing.'+id]=id.replace('_',' ').title()
 im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im);dark=(39,48,54,255);mid=(100,115,125,255);hi=(167,179,187,255);orange=(231,133,37,255)
 if id=='cargo_trailer':d.rectangle((1,4,12,11),fill=dark);d.rectangle((2,5,11,9),fill=mid);d.line((3,5,10,5),fill=hi);d.rectangle((3,11,6,13),fill=dark);d.rectangle((9,11,12,13),fill=dark);d.line((12,9,15,9),fill=hi)
 elif id=='snow_plow':d.polygon([(2,4),(13,2),(14,11),(3,13)],fill=dark);d.polygon([(3,5),(12,3),(13,10),(4,12)],fill=mid);d.line((4,12,13,10),fill=hi)
 elif id=='amber_beacon':d.rectangle((3,10,12,13),fill=dark);d.rectangle((5,3,10,9),fill=orange);d.line((6,4,6,8),fill=(255,220,102,255))
 elif id=='attachment_tool':d.line((4,13,11,6),fill=hi,width=3);d.arc((7,1,15,9),0,270,fill=mid,width=3)
 else:d.rectangle((2,4,14,8),fill=dark);d.rectangle((3,5,12,7),fill=mid);d.rectangle((5,9,7,13),fill=dark);d.rectangle((10,2,13,4),fill=(124,172,196,255));d.rectangle((13,5,15,7),fill=hi)
 P(prefix+'textures/item/'+id+'.png',im);J(prefix+'models/item/'+id+'.json',{'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/'+id}})
z.close();Path('tools/winter_assets_017.b64').write_text(base64.b64encode(buf.getvalue()).decode())
(A/'lang/en_us.json').write_text(json.dumps(lang,indent=2))
