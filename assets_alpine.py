from pathlib import Path
import json, random, math, wave, struct
from PIL import Image,ImageDraw
r=Path('skiing/src/main/resources');a=r/'assets/daldonsskiing';d=r/'data/daldonsskiing'
def dump(p,v):
 p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(v,indent=2,ensure_ascii=False))
colors={'white':'f9fffe','orange':'f9801d','magenta':'c74ebd','light_blue':'3ab3da','yellow':'fed83d','lime':'80c71f','pink':'f38baa','gray':'474f52','light_gray':'9d9d97','cyan':'169c9c','purple':'8932b8','blue':'3c44aa','brown':'835432','green':'5e7c16','red':'b02e26','black':'1d1d21'}
rng=random.Random(741)
im=Image.new('RGBA',(64,64)); pix=im.load()
for y in range(64):
 for x in range(64):
  n=rng.choice([217,227,233,238,245,250]);pix[x,y]=(n,n,n,255)
im.save(a/'textures/entity/alpine.png')
for kind in ['snowboard','skis']:
 for name,col in [('','43a3a8'),*colors.items()]:
  ident=(name+'_' if name else '')+kind
  im=Image.new('RGBA',(16,16));dr=ImageDraw.Draw(im);c=tuple(bytes.fromhex(col));dark=tuple(int(x*.57) for x in c);light=tuple(min(255,int(x*1.25)) for x in c)
  if kind=='snowboard':
   for i in range(1,14):
    x=13-i;y=14-i;dr.rectangle((x-1,y-1,x+1,y+1),fill=dark);dr.point((x,y),fill=c);dr.point((x+1,y),fill=light)
   for x,y in [(5,6),(9,10)]:dr.line((x-2,y+2,x+2,y-2),fill='#484d4e',width=2)
  else:
   for off in [0,4]:
    for i in range(12):x=1+i;y=14-i-off;dr.point((x,y),fill=c);dr.point((x,y-1),fill=dark)
    dr.rectangle((6,7-off,8,8-off),fill='#494e4e')
  im.save(a/'textures/item'/f'{ident}.png')
  dump(a/'models/item'/f'{ident}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/'+ident}})
  if name:dump(d/'recipes'/f'{ident}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':'daldonsskiing:'+kind},{'item':'minecraft:'+name+'_dye'}],'result':{'item':'daldonsskiing:'+ident}})
  else:dump(d/'recipes'/f'{ident}.json',{'type':'minecraft:crafting_shaped','pattern':[' PI','PLP','IP '],'key':{'P':{'tag':'minecraft:planks'},'I':{'item':'minecraft:iron_ingot'},'L':{'item':'minecraft:leather'}},'result':{'item':'daldonsskiing:'+ident}} if kind=='snowboard' else {'type':'minecraft:crafting_shaped','pattern':['IPI','PLP','IPI'],'key':{'P':{'tag':'minecraft:planks'},'I':{'item':'minecraft:iron_ingot'},'L':{'item':'minecraft:leather'}},'result':{'item':'daldonsskiing:'+ident}})
# original vintage industrial console, with screen, brass rims, buttons and lever
tex=a/'textures/block/cable_console.png';tex.parent.mkdir(exist_ok=True,parents=True)
im=Image.new('RGB',(16,16));dr=ImageDraw.Draw(im)
for y in range(16):
 for x in range(16):
  v=rng.randint(-9,9);dr.point((x,y),fill=(83+v,79+v,67+v))
im.save(tex)
def el(f,t,mat):
 return {'from':f,'to':t,'faces':{k:{'texture':'#'+mat} for k in ['north','south','east','west','up','down']}}
textures={'case':'daldonsskiing:block/cable_console','brass':'minecraft:block/raw_gold_block','screen':'minecraft:block/oxidized_copper','dark':'minecraft:block/polished_deepslate','red':'minecraft:block/red_concrete','green':'minecraft:block/lime_concrete','handle':'minecraft:block/iron_block','particle':'#case'}
elements=[el([1,0,1],[15,11,15],'case'),el([0,10,0],[16,12,16],'brass'),el([1,12,7],[15,16,15],'case'),el([2,12.4,6.6],[14,15.4,7],'dark'),el([3,12.8,6.4],[13,15,6.6],'screen'),el([2,12,2],[5,13,5],'red'),el([6,12,2],[9,13,5],'green'),el([11,12,2],[14,13,5],'dark'),el([12,13,3],[13,16,4],'handle'),el([11.4,15,2.4],[13.6,16,4.6],'red')]
dump(a/'models/block/cable_controller.json',{'textures':textures,'elements':elements})
dump(a/'blockstates/cable_controller.json',{'variants':{'facing='+f:{'model':'daldonsskiing:block/cable_controller',**({'y':rot} if rot else {})} for f,rot in [('north',0),('east',90),('south',180),('west',270)]}})
dump(a/'models/item/cable_controller.json',{'parent':'daldonsskiing:block/cable_controller'})
dump(d/'recipes/cable_controller.json',{'type':'minecraft:crafting_shaped','pattern':['IGI','RCR','III'],'key':{'I':{'item':'minecraft:iron_ingot'},'G':{'item':'minecraft:glass'},'R':{'item':'minecraft:redstone'},'C':{'item':'minecraft:copper_ingot'}},'result':{'item':'daldonsskiing:cable_controller'}})
dump(d/'loot_tables/blocks/cable_controller.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'daldonsskiing:cable_controller'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
for loc in ['en_us','el_gr']:
 p=a/'lang'/f'{loc}.json';v=json.loads(p.read_text());v.update({'block.daldonsskiing.cable_controller':'Cable Control Console','entity.daldonsskiing.alpine_gear':'Alpine equipment','subtitles.daldonsskiing.alpine_slide':'Snow sliding'})
 for kind in ['snowboard','skis']:
  for color in ['']+list(colors):
   ident=(color+'_' if color else '')+kind;v['item.daldonsskiing.'+ident]=(color.replace('_',' ').title()+' ' if color else '')+('Snowboard' if kind=='snowboard' else 'Skis')
 dump(p,v)
p=a/'sounds.json';v=json.loads(p.read_text());v['alpine_slide']={'subtitle':'subtitles.daldonsskiing.alpine_slide','sounds':[{'name':'daldonsskiing:alpine/slide','stream':False}]};dump(p,v)
# Original synthesized snow friction loop (filtered noise, no copied sound)
rate=22050;n=rate*3;out=[];low=0;slow=0
for i in range(n):
 white=rng.uniform(-1,1);low=.78*low+.22*white;slow=.991*slow+.009*white
 v=(low-slow)*.58+white*.08;out.append(int(max(-1,min(1,v))*22000))
for i in range(600):
 f=i/600;out[i]=int(out[i]*f);out[-i-1]=int(out[-i-1]*f)
with wave.open('/tmp/alpine_slide.wav','wb') as w:w.setparams((1,2,rate,n,'NONE','not compressed'));w.writeframes(struct.pack('<'+'h'*n,*out))
