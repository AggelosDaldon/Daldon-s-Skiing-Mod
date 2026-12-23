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
