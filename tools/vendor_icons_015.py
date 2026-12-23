"""Generate original two-block vending terminals and model-derived inventory sprites."""
from model_icons import *
import zipfile,io,base64,json
from PIL import Image,ImageDraw,ImageFont
from pathlib import Path
B=A/'models/block'; I=A/'models/item'; T=A/'textures/block'; D=Path('src/main/resources/data/daldonsskiing')
def dump(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,indent=2)+'\n')
def make_texture(name,c,style='case'):
    im=Image.new('RGBA',(32,32),(*c,255));d=ImageDraw.Draw(im)
    d.rectangle((0,0,31,31),outline=tuple(max(0,v-20) for v in c),width=1)
    if style=='case':
        d.line((1,1,30,1),fill=tuple(min(255,v+27) for v in c));d.line((1,1,1,30),fill=tuple(min(255,v+12) for v in c))
        for y in range(4,31,6):d.line((3,y,28,y),fill=tuple(max(0,v-4) for v in c))
    im.save(T/f'{name}.png',optimize=True)
make_texture('kiosk_case',(55,66,74));make_texture('kiosk_trim',(103,119,128));make_texture('kiosk_dark',(24,32,37))
THEMES={
 'ski_vendor':((65,164,203),'SKI'),
 'vehicle_vendor':((232,148,62),'AUTO'),
 'cable_vendor':((91,188,153),'LIFT')
}
CUBEFACES=['up','down','north','south','east','west']
def element(a,b,texture,front=None):
    f={n:{'texture':'#'+texture} for n in CUBEFACES}
    if front:f['north']={'texture':'#'+front,'uv':[0,0,16,16]}
    return {'from':a,'to':b,'faces':f}
for name,(accent,label) in THEMES.items():
    # original pixel-art terminal interface. Each specialist gets a distinct pictogram.
    scr=Image.new('RGBA',(32,32),(13,30,39,255));d=ImageDraw.Draw(scr)
    d.rectangle((0,0,31,31),fill=(14,31,40),outline=(37,65,76),width=1)
    d.rectangle((2,2,29,9),fill=tuple(max(0,int(v*.55)) for v in accent))
    d.text((16,5),label,fill=(229,240,240),anchor='mm',font=ImageFont.load_default())
    if label=='SKI':
        d.polygon([(3,20),(11,10),(19,20)],fill=(64,94,105));d.polygon([(7,15),(11,10),(15,15)],fill=(218,236,237))
        d.line((9,25,24,12),fill=accent,width=3);d.line((13,27,28,14),fill=(171,223,236),width=2)
    elif label=='AUTO':
        d.rectangle((4,17,28,23),fill=accent);d.polygon([(7,17),(12,11),(22,11),(26,17)],fill=accent)
        d.rectangle((12,12,21,16),fill=(48,78,94));d.rectangle((5,21,10,26),fill=(10,18,23));d.rectangle((22,21,27,26),fill=(10,18,23))
        d.rectangle((3,19,5,21),fill=(233,230,179))
    else:
        d.line((3,12,29,9),fill=(155,178,180),width=2);d.line((16,11,16,14),fill=accent,width=2)
        d.rounded_rectangle((7,14,25,25),radius=2,fill=accent,outline=(180,216,211))
        d.rectangle((9,16,23,21),fill=(29,62,70));d.line((16,16,16,25),fill=(186,218,212))
    for x in range(4,29,5):d.rectangle((x,28,x+2,29),fill=accent if x<18 else (51,76,81))
    scr.save(T/f'{name}_screen.png',optimize=True)
    # lower payment-control panel
    panel=Image.new('RGBA',(32,32),(44,55,61,255));d=ImageDraw.Draw(panel)
    d.rectangle((0,0,31,31),outline=(82,95,101),width=1);d.rectangle((2,2,29,4),fill=accent)
    d.rectangle((3,7,17,15),fill=(12,24,29),outline=(102,124,132));d.rectangle((5,9,15,12),fill=(104,196,157))
    for y in (8,12,16):
        for x in (21,25):d.rectangle((x,y,x+2,y+2),fill=(142,158,164))
    d.rectangle((4,20,19,23),fill=(10,19,24),outline=(114,126,133));d.rectangle((22,21,27,24),fill=accent)
    for y in (26,28):d.line((4,y,27,y),fill=(20,28,33),width=1)
    panel.save(T/f'{name}_panel.png',optimize=True)
    make_texture(f'{name}_accent',accent,'accent')
    tx={k:'daldonsskiing:block/'+v for k,v in {'case':'kiosk_case','trim':'kiosk_trim','dark':'kiosk_dark','screen':name+'_screen','panel':name+'_panel','accent':name+'_accent','particle':'kiosk_case'}.items()}
    lower=[
      element([1,0,1],[15,2,15],'dark'),element([2,2,2],[14,16,15],'case'),
      element([1,2,2],[2,16,15],'trim'),element([14,2,2],[15,16,15],'trim'),
      element([2,4,1],[14,14,2],'dark','panel'),
      element([2,15,1],[14,16,3],'accent'),
      element([2,2,1],[14,3,3],'trim')
    ]
    upper=[
      element([2,0,2],[14,14,15],'case'),element([1,0,2],[2,14,15],'trim'),
      element([14,0,2],[15,14,15],'trim'),element([1,14,1],[15,16,15],'dark'),
      element([2,2,1],[14,13,2],'dark'),element([3,3,.75],[13,12,1],'case','screen'),
      element([2,13,1],[14,14,3],'accent'),element([3,1,1],[13,2,2],'accent')
    ]
    dump(B/(name+'.json'),{'textures':tx,'elements':lower})
    dump(B/(name+'_upper.json'),{'textures':tx,'elements':upper})
    states={}
    for half in ('lower','upper'):
        for direction,y in [('north',0),('east',90),('south',180),('west',270)]:
            obj={'model':'daldonsskiing:block/'+name+('_upper' if half=='upper' else '')}
            if y:obj['y']=y
            states[f'facing={direction},half={half}']=obj
    dump(A/'blockstates'/f'{name}.json',{'variants':states})
    dump(I/f'{name}.json',{'parent':'daldonsskiing:block/'+name})
    dump(D/'loot_tables/blocks'/f'{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'daldonsskiing:'+name}],'conditions':[{'condition':'minecraft:block_state_property','block':'daldonsskiing:'+name,'properties':{'half':'lower'}},{'condition':'minecraft:survives_explosion'}]}]})
    if name!='ski_vendor':
        part='minecraft:minecart' if name=='vehicle_vendor' else 'minecraft:chain'
        dump(D/'recipes'/f'{name}.json',{'type':'minecraft:crafting_shaped','pattern':['IGI','IRI','ICI'],'key':{'I':{'item':'minecraft:iron_ingot'},'G':{'item':'minecraft:glass_pane'},'R':{'item':'minecraft:redstone'},'C':{'item':part}},'result':{'item':'daldonsskiing:'+name}})
# Render actual JSON block/item cuboids and textures into inventory-only icon sprites.
VANILLA={'iron_block':(186,190,192),'gray_concrete':(75,81,84),'black_concrete':(27,30,33),'red_terracotta':(155,76,59),'yellow_terracotta':(188,140,51),'green_terracotta':(85,94,57)}
def block_scene(models):
    # one atlas tile per resolved texture; existing textures are sampled, vanilla fallback approximates its palette faithfully.
    texnames=[];fs=[]
    def texname(d,k):
        while k.startswith('#'):k=d['textures'][k[1:]]
        return k
    for model,dy in models:
        for el in model.get('elements',[]):
            pts=cube(el['from'],el['to'])
            r=el.get('rotation');m=np.eye(4)
            if r:
                rot=[0,0,0];rot['xyz'.index(r['axis'])]=r['angle'];m=transform(rot,r['origin'])
            pts=pts@m[:3,:3].T+m[:3,3];pts[:,1]+=dy
            for face,info in el['faces'].items():
                if face not in FACES:continue
                name=texname(model,info['texture'])
                if name not in texnames:texnames.append(name)
                ti=texnames.index(name);u,v,U,V=np.array(info.get('uv',[0,0,16,16]))*2
                st=np.array([[u+ti*32,v],[U+ti*32,v],[U+ti*32,V],[u+ti*32,V]],float);st=np.roll(st,info.get('rotation',0)//90,axis=0)
                idx,n=FACES[face];fs.append((pts[idx],m[:3,:3]@n,st,False,None))
    im=Image.new('RGBA',(len(texnames)*32,32))
    for j,key in enumerate(texnames):
        if key.startswith('daldonsskiing:'):
            p=A/'textures'/(key.split(':')[1]+'.png');t=Image.open(p).convert('RGBA').resize((32,32),Image.Resampling.NEAREST)
        else:
            c=VANILLA.get(key.split('/')[-1],(140,145,147));t=Image.new('RGBA',(32,32),(*c,255));d=ImageDraw.Draw(t);d.rectangle((0,0,31,31),outline=tuple(max(0,x-13) for x in c))
        im.paste(t,(j*32,0))
    return scene(fs,np.array(im),cam=(1.15,.85,-1.55))()
icons=[]
for n in ['ski_rack','pole_rack','snowboard_rack','cable_station','cable_support','cable_controller','cable_display','ski_pole',*THEMES]:
    if n=='ski_pole':models=[(json.load(open(I/f'{n}.json')),0)]
    else:
        models=[(json.load(open(B/f'{n}.json')),0)]
        if n in THEMES:models.append((json.load(open(B/f'{n}_upper.json')),16))
    save(block_scene(models),n);icons.append(n)
    dump(I/'icons'/f'{n}.json',{'parent':'minecraft:item/generated','gui_light':'front','textures':{'layer0':'daldonsskiing:item/'+n}})
# Bare vehicle icons, and four authentic attachment submeshes of V2.5.
p=bb(next(U.glob('Black_Expedition_Pickup_V2.5_1to1*bbmodel')))
groups={g['name'] for g in p['outliner'] if type(g)==dict}
gear={'pickup_bed_bar':{'bed_sports_bar'},'pickup_beacon':{'beacon_mount','beacon_lens','beacon_rotor'},'pickup_roof_lights':{'roof_spot_mount','roof_spot_lights'},'pickup_plow':{'plow_mount','plow_blade','plow_ram'}}
excluded=set().union(*gear.values())|{'cargo_1','cargo_2','cargo_3'}
# The in-game chassis has a reflected X axis. Reflect the icon too.
def reflect(faces):return [(pts*np.array([-1,1,1]),normal*np.array([-1,1,1]),uv,paint,flat) for pts,normal,uv,paint,flat in faces]
variants('expedition_pickup',scene(reflect(bbfaces(p,ignored=excluded)),atlas(p),rgba(A/'textures/entity/expedition_pickup_dye.png'),cam=(1.25,1.05,-1.6)),FIRE,black_original=True)
for n,g in gear.items():
    save(scene(reflect(bbfaces(p,ignored=groups-g)),atlas(p),cam=(1.25,.85,-1.5))(),n);icons.append(n)
    dump(I/f'{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'daldonsskiing:item/'+n}})
# Remove the retired weapon recipe and assets from the generated archive; preserve only an inert old-save ID.
zp=Path('tools/winter_assets_017.b64');old=zipfile.ZipFile(io.BytesIO(base64.b64decode(zp.read_text())));buf=io.BytesIO()
with zipfile.ZipFile(buf,'w',zipfile.ZIP_DEFLATED) as z:
    for n in old.namelist():
        if 'snowball_launcher' not in n:z.writestr(n,old.read(n))
zp.write_text(base64.b64encode(buf.getvalue()).decode()+'\n')
dump(I/'snowball_launcher.json',{'parent':'minecraft:item/generated','textures':{'layer0':'minecraft:item/paper'}})
lang=json.load(open(A/'lang/en_us.json'))
for n,txt in {'ski_vendor':'Ski Equipment Vendor','vehicle_vendor':'Vehicle & Accessories Vendor','cable_vendor':'Cable Car Equipment Vendor'}.items():lang['block.daldonsskiing.'+n]=txt
for n,txt in {'pickup_bed_bar':'Pickup Sports Bar','pickup_beacon':'Pickup Amber Beacon','pickup_roof_lights':'Pickup Roof Lights','pickup_plow':'Pickup Snow Plow','snowball_launcher':'Retired Equipment'}.items():lang['item.daldonsskiing.'+n]=txt
dump(A/'lang/en_us.json',lang)
# Preview exact generated GUI sprites.
names=['ski_vendor','vehicle_vendor','cable_vendor','expedition_pickup','pickup_bed_bar','pickup_beacon','pickup_roof_lights','pickup_plow','ski_rack','pole_rack','snowboard_rack','ski_pole','cable_station','cable_support','cable_controller','cable_display']
out=Image.new('RGB',(800,480),(213,217,220));draw=ImageDraw.Draw(out)
for i,n in enumerate(names):
    x=i%4*200;y=i//4*120;draw.rounded_rectangle((x+5,y+5,x+195,y+115),radius=7,fill=(178,186,192),outline=(150,158,165))
    pic=Image.open(A/'textures/item'/f'{n}.png').convert('RGBA');big=pic.resize((80,80),Image.Resampling.NEAREST);out.paste(big,(x+51,y+8),big)
    thumb=pic.resize((16,16),Image.Resampling.LANCZOS);out.paste(thumb,(x+144,y+41),thumb);draw.text((x+100,y+102),n.replace('_',' '),fill=(33,42,49),anchor='mm')
out.save('../delivery/Skiing-0.1.15-Vendors-and-Icons.png')
print('Created three screen-equipped 2-block vendors, 11 GUI block/pole sprites, 4 pickup attachment sprites, 17 bare pickup sprites.')
