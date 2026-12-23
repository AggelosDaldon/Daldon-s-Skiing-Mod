"""Orthographic sprite renderer for the original supplied Blockbench models.
Uses actual cuboids, nested pivots, UV atlas and paint parts. No game model assets
are modified. Run with the supplied model files in ../upload and ../model_inputs.
"""
from pathlib import Path
import base64, io, json, math, re, zipfile
import numpy as np
from PIL import Image, ImageDraw

A=Path('src/main/resources/assets/daldonsskiing')
U=Path('../upload')
SIZE=160
OUT=64
NAMES=['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black']
FIRE=[0xF0F0F0,0xEB8844,0xC354CD,0x6689D3,0xDECF2A,0x41CD34,0xD88198,0x434343,0xABABAB,0x287697,0x7B2FBE,0x253192,0x51301A,0x3B511A,0xB3312C,0x1E1B1B]
DIFF=[0xF9FFFE,0xF9801D,0xC74EBD,0x3AB3DA,0xFED83D,0x80C71F,0xF38BAA,0x474F52,0x9D9D97,0x169C9C,0x8932B8,0x3C44AA,0x835432,0x5E7C16,0xB02E26,0x1D1D21]
def rgb(h):return np.array([(h>>16)&255,(h>>8)&255,h&255])/255.
def rgba(path):return np.array(Image.open(path).convert('RGBA'))
def bb(f):return json.load(open(f))
def atlas(d):return np.array(Image.open(io.BytesIO(base64.b64decode(d['textures'][0]['source'].split(',',1)[1]))).convert('RGBA'))
def transform(rot,origin):
    x,y,z=np.radians(rot);cx,sx=np.cos(x),np.sin(x);cy,sy=np.cos(y),np.sin(y);cz,sz=np.cos(z),np.sin(z)
    rx=np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
    ry=np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])
    rz=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
    m=rz@ry@rx; o=np.array(origin); q=np.eye(4);q[:3,:3]=m;q[:3,3]=o-m@o;return q
# Face vertices in UV order (top-left, top-right, bottom-right, bottom-left).
FACES={'north':([3,2,1,0],[0,0,-1]),'south':([6,7,4,5],[0,0,1]),'west':([7,3,0,4],[-1,0,0]),'east':([2,6,5,1],[1,0,0]),'up':([7,6,2,3],[0,1,0]),'down':([0,1,5,4],[0,-1,0])}
def cube(lo,hi):
    x,y,z=lo;X,Y,Z=hi
    return np.array([[x,y,z],[X,y,z],[X,Y,z],[x,Y,z],[x,y,Z],[X,y,Z],[X,Y,Z],[x,Y,Z]],float)
def bbfaces(model,ignored=(),paint=()):
    lookup={e['uuid']:e for e in model['elements']}; result=[]
    def walk(o,t,parents):
        if isinstance(o,str):
            e=lookup[o];m=t@transform(e.get('rotation',[0,0,0]),e.get('origin',[0,0,0]))
            pts=cube(e['from'],e['to'])@m[:3,:3].T+m[:3,3]
            for f,info in e['faces'].items():
                if f not in FACES or info.get('texture') is None or 'uv' not in info:continue
                idx,n=FACES[f];u,v,U,V=info['uv'];uv=np.array([[u,v],[U,v],[U,V],[u,V]],float)
                r=info.get('rotation',0)//90;uv=np.roll(uv,r,axis=0)
                result.append((pts[idx],m[:3,:3]@n,uv,e['name'] in paint or any(p in paint for p in parents),None))
            return
        if not o.get('export',True) or o.get('name') in ignored:return
        m=t@transform(o.get('rotation',[0,0,0]),o.get('origin',[0,0,0]))
        for c in o.get('children',[]):walk(c,m,parents+[o.get('name')])
    for g in model['outliner']:walk(g,np.eye(4),[])
    return result
def primitive(lo,hi,color,paint=False,rotation=(0,0,0),origin=(0,0,0)):
    m=transform(rotation,origin);pts=cube(lo,hi)@m[:3,:3].T+m[:3,3]
    return [(pts[idx],m[:3,:3]@n,None,paint,np.array([*color,255])) for idx,n in FACES.values()]

def scene(faces,tex=None,dye_atlas=None,cam=(1.1,.95,-1.45),neutral_snow=False):
    view=np.array(cam,float);view/=np.linalg.norm(view)
    right=np.cross(view,[0,1,0]);right/=np.linalg.norm(right);up=np.cross(right,view)
    allv=np.concatenate([f[0] for f in faces]);project=np.array([right,-up,view])
    ext=allv@project.T;lo=ext[:,:2].min(axis=0);hi=ext[:,:2].max(axis=0)
    scale=(SIZE-18)/max(hi-lo);center=(lo+hi)/2
    zbuf=np.full((SIZE,SIZE),-1e10);base=np.zeros((SIZE,SIZE,4),float);neutral=np.zeros((SIZE,SIZE,3),float);mask=np.zeros((SIZE,SIZE),bool);glasses=[]
    sun=np.array([-.45,1,-.65]);sun=sun/np.linalg.norm(sun)
    for pts,n,uv,paint,flat in faces:
        if np.dot(n,view)<=1e-6:continue
        n=n/max(1e-6,np.linalg.norm(n));light=.75+.29*max(0,np.dot(n,sun))+.10*max(0,n[1])
        q=pts@project.T;q[:,:2]=(q[:,:2]-center)*scale+SIZE/2
        for ids in ((0,1,2),(0,2,3)):
            tri=q[list(ids)];l=np.maximum(0,np.floor(tri[:,:2].min(axis=0)).astype(int));h=np.minimum(SIZE-1,np.ceil(tri[:,:2].max(axis=0)).astype(int))
            if np.any(h<l):continue
            X,Y=np.meshgrid(np.arange(l[0],h[0]+1)+.5,np.arange(l[1],h[1]+1)+.5)
            p0,p1,p2=tri[:,:2];v1=p1-p0;v2=p2-p0;det=v1[0]*v2[1]-v1[1]*v2[0]
            if abs(det)<1e-8:continue
            b=((X-p0[0])*v2[1]-(Y-p0[1])*v2[0])/det;c=(v1[0]*(Y-p0[1])-v1[1]*(X-p0[0]))/det;a=1-b-c
            inside=(a>=-1e-6)&(b>=-1e-6)&(c>=-1e-6)
            yy,xx=np.where(inside);yy+=l[1];xx+=l[0]
            if not len(xx):continue
            a=a[inside];b=b[inside];c=c[inside]
            depth=a*tri[0,2]+b*tri[1,2]+c*tri[2,2]
            if flat is None:
                t=uv[list(ids)];st=a[:,None]*t[0]+b[:,None]*t[1]+c[:,None]*t[2]
                u=np.clip(st[:,0].astype(int),0,tex.shape[1]-1);v=np.clip(st[:,1].astype(int),0,tex.shape[0]-1)
                cols=tex[v,u].astype(float);nr=cols[:,:3].copy();pm=np.full(len(xx),paint,dtype=bool)
                if dye_atlas is not None:
                    d=dye_atlas[v,u];pm=d[:,3]>127;nr=d[:,:3].astype(float)
                elif neutral_snow and paint:
                    lum=nr@np.array([.2126,.7152,.0722]);nr=np.repeat(np.clip(100+lum*3,30,255)[:,None],3,axis=1)
            else:
                cols=np.repeat(flat[None,:],len(xx),axis=0).astype(float);nr=cols[:,:3].copy();pm=np.full(len(xx),paint,dtype=bool)
            cols[:,:3]=np.clip(cols[:,:3]*light,0,255);nr=np.clip(nr*light,0,255)
            op=(cols[:,3]>=245)&(depth>=zbuf[yy,xx]);Y0,X0=yy[op],xx[op]
            zbuf[Y0,X0]=depth[op];base[Y0,X0]=cols[op];neutral[Y0,X0]=nr[op];mask[Y0,X0]=pm[op]
            tr=(cols[:,3]>0)&(cols[:,3]<245)
            if np.any(tr):glasses.append((yy[tr],xx[tr],depth[tr],cols[tr]))
    def output(dye=None):
        out=base.copy()
        if dye is not None:out[mask,:3]=neutral[mask]*dye
        for y,x,z,c in sorted(glasses,key=lambda q:q[2].mean()):
            keep=z>=zbuf[y,x]-1e-5;y,x,c=y[keep],x[keep],c[keep]
            a=c[:,3:4]/255.;old=out[y,x];oa=old[:,3:4]/255.;na=a+oa*(1-a)
            out[y,x,:3]=(c[:,:3]*a+old[:,:3]*oa*(1-a))/np.maximum(na,1e-6);out[y,x,3:4]=na*255
        return Image.fromarray(np.uint8(np.clip(out,0,255)),'RGBA').resize((OUT,OUT),Image.Resampling.LANCZOS)
    return output

def save(im,n):im.save(A/'textures/item'/f'{n}.png',optimize=True)
def variants(name,render,colors,default=None,black_original=False):
    save(render(default),name)
    for n,c in zip(NAMES,colors):save(render(None if n=='black' and black_original else rgb(c)),n+'_'+name)
if __name__ == "__main__":
    # Actual truck and sled, in unloaded inventory state. Truck includes the installed accessories.
    p=bb(next(U.glob('Black_Expedition_Pickup_V2.5_1to1*bbmodel')))
    variants('expedition_pickup',scene(bbfaces(p,ignored={'cargo_1','cargo_2','cargo_3','bed_sports_bar','beacon_mount','beacon_lens','beacon_rotor','roof_spot_mount','roof_spot_lights','plow_mount','plow_blade','plow_ram'}),atlas(p),rgba(A/'textures/entity/expedition_pickup_dye.png'),cam=(1.25,1.05,-1.6)),FIRE,black_original=True)
    s=bb('../model_inputs/base/Black_Snowmobile_1to1.bbmodel')
    java=Path('src/main/java/com/daldon/skiing/client/model/BlackSnowmobileModel.java').read_text()
    paint=set(re.findall(r'getChild\("([^"]+)"\)',java.split('paintParts = new ModelPart[]{',1)[1].split('};',1)[0]))
    variants('snowmobile',scene(bbfaces(s,paint=paint),atlas(s),cam=(1.05,.95,-1.45),neutral_snow=True),FIRE,black_original=True)
    # Two alpine gear models use exactly the dimensions and curvature of AlpineRenderer.
    hardware=(103,112,113);metal=(200,206,207)
    def gear(board):
        f=[]
        def add(a,b,col=(234,235,236),paint=False,rot=(0,0,0),pivot=(0,0,0)):f.extend(primitive(a,b,col,paint,rot,pivot))
        if board:
            add((-3.65,0,-10.5),(3.65,.8,10.5),paint=True)
            for side in (-1,1):
                z=side*10.5;add((-4,0,min(z,z+side*3.8)),(4,.8,max(z,z+side*3.8)),paint=True,rot=(-side*math.degrees(.20),0,0),pivot=(0,0,z))
                z=side*14.1;add((-2.8,.7,min(z,z+side*1.5)),(2.8,1.5,max(z,z+side*1.5)),paint=True,rot=(-side*math.degrees(.34),0,0),pivot=(0,.7,z))
            for z in (-5,5):
                add((-2.9,.8,z-2.1),(2.9,1.7,z+2.1),hardware)
                for x in (-3,2.25):add((x,1.7,z-2.1),(x+.75,3.3,z+2.1),hardware)
                add((-2.2,3.25,z-1.6),(2.2,3.8,z-.5),metal);add((-2.2,2.95,z+.6),(2.2,3.5,z+1.6),hardware)
        else:
            for x in (-3,3):
                add((x-1.35,0,-13),(x+1.35,.7,13),paint=True)
                for side in (-1,1):
                    z=side*13;add((x-1.6,0,min(z,z+side*3)),(x+1.6,.7,max(z,z+side*3)),paint=True,rot=(-side*math.degrees(.30),0,0),pivot=(x,0,z))
                add((x-1.3,.7,-3),(x+1.3,1.5,3),hardware)
                add((x-1.5,1.5,-3),(x+1.5,2.8,-1.6),metal);add((x-1.3,1.5,1.6),(x+1.3,3.1,3),hardware)
        return scene(f,cam=(1.05,2.4,-1.1))
    for n,b in [('snowboard',True),('skis',False)]:variants(n,gear(b),DIFF,default=np.array([.24,.61,.65]))
    # Attachment model atlases: no fabricated shapes, use empty trailer from the newest pack.
    z=zipfile.ZipFile(next(U.glob('Snowmobile_Attachments_V2*zip')))
    attachments={}
    for n,model in [('cargo_trailer','Cargo_Sled.bbmodel'),('snow_plow','Wide_Snowplow.bbmodel'),('amber_beacon','Warning_Beacon.bbmodel')]:
        p=json.loads(z.read(model));attachments[n]=scene(bbfaces(p,ignored={'cargo_1','cargo_2','cargo_3'}),atlas(p),cam=(1.2,.9,-1.55) if n!='amber_beacon' else (1.3,.5,-1.2))()
    # Tools have no entity mesh. Give their existing silhouettes original chunky steel geometry.
    def tool(n):
        f=[]
        def box(a,b,c,rot=(0,0,0),pivot=(0,0,0)):f.extend(primitive(a,b,c,rotation=rot,origin=pivot))
        steel=(139,153,161);dark=(66,75,82);edge=(196,205,208);black=(39,46,51)
        if n=='attachment_tool':
            box((-1,0,-.8),(1,12,.8),steel);box((-1.15,.0,-.95),(1.15,6,.95),dark)
            box((-3,10,-1),(3,12,1),steel);box((-3,12,-1),(-1.35,17,1),edge,rot=(0,0,12),pivot=(-2,12,0));box((1.35,12,-1),(3,17,1),edge,rot=(0,0,-12),pivot=(2,12,0))
        elif n=='cable_linker':
            box((-1,0,-1),(1,11,1),dark);box((-.7,2,-1.2),(.7,9,-.9),edge)
            box((-2.4,10,-1.6),(2.4,15,1.6),steel);box((-1.8,10.6,-1.7),(1.8,14.4,-1.55),(230,145,48));box((-1.8,10.6,1.55),(1.8,14.4,1.7),(230,145,48))
        else:
            box((-2,4,-9),(2,8,7),dark);box((-1.55,4.6,-12),(1.55,7.4,-9),steel);box((-1.1,5,-12.1),(1.1,7,-11.9),black)
            box((-1.6,8,-2),(1.6,11,3),(121,176,194));box((-1.2,11,-1.6),(1.2,11.8,2.6),(192,223,230));box((-1,0,1),(1,4,3.5),black)
            box((-2.3,4,5),(2.3,8.5,7.6),steel)
        return scene(f,cam=(1.4,.75,-1.1) if n!='snowball_launcher' else (1.15,1,-1.6))()
    attachments['attachment_tool']=tool('attachment_tool')
    save(tool('cable_linker'),'cable_linker')
    # Generated legacy resource package stays the sole owner of these paths.
    zp=Path('tools/winter_assets_017.b64')
    old=zipfile.ZipFile(io.BytesIO(base64.b64decode(zp.read_text())));buf=io.BytesIO()
    with zipfile.ZipFile(buf,'w',zipfile.ZIP_DEFLATED) as out:
        for name in old.namelist():
            stem=Path(name).stem
            if name.endswith('.png') and stem in attachments:
                b=io.BytesIO();attachments[stem].save(b,format='PNG',optimize=True);raw=b.getvalue()
            else:raw=old.read(name)
            out.writestr(name,raw)
    zp.write_text(base64.b64encode(buf.getvalue()).decode()+'\n')
    # Preview: same alpha sprites as the actual inventory, 64px and vanilla-scale thumbnail.
    names=['expedition_pickup','red_expedition_pickup','snowmobile','blue_snowmobile','cargo_trailer','snow_plow','amber_beacon','attachment_tool','cable_linker','snowboard','skis','red_snowboard','blue_skis','white_snowmobile','green_expedition_pickup']
    im=Image.new('RGB',(800,480),(213,217,220));draw=ImageDraw.Draw(im)
    for i,n in enumerate(names):
        icon=attachments[n] if n in attachments else Image.open(A/'textures/item'/f'{n}.png').convert('RGBA')
        x=i%4*200;y=i//4*120;draw.rounded_rectangle((x+5,y+5,x+195,y+115),radius=7,fill=(178,186,192),outline=(150,158,165))
        sprite=icon.resize((80,80),Image.Resampling.NEAREST);im.paste(sprite,(x+51,y+8),sprite)
        thumb=icon.resize((16,16),Image.Resampling.LANCZOS);im.paste(thumb,(x+144,y+41),thumb)
        label=n.replace('_',' ');draw.text((x+100,y+102),label,fill=(33,42,49),anchor='mm')
    im.save('../delivery/Skiing-0.1.14-Icons.png')
    print('Inventory textures generated: 68 dyed/base vehicles and alpine gear, 6 accessories/tools; block items retain their exact native 3D model.')
