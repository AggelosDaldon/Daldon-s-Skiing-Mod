from pathlib import Path
from PIL import Image,ImageDraw
import re,random,math,json,struct
P=Path('skiing'); J=P/'src/main/java/com/daldon/skiing'; A=P/'src/main/resources/assets/daldonsskiing'
p=J/'client/SnowmobileRenderer.java';s=p.read_text()
# fundamentally revised profile: long squared metal chassis and an angular tapered nose
s=s.replace('box(b,"rear_tunnel",5','box(b,"rear_tunnel",0').replace('box(b,"engine_cradle",8','box(b,"engine_cradle",0')
s=s.replace('box(b,"rear_fender",0,-5.65F,10.8F,6.1F,11.3F,1.4F,10.4F);','box(b,"rear_fender",0,-5.8F,10.2F,5.2F,11.6F,2.0F,11.3F);')
s=s.replace('b.addOrReplaceChild("bonnet",add(CubeListBuilder.create(),0,-5.35F,-2F,-7F,10.7F,3.8F,14F),PartPose.offsetAndRotation(0,9.3F,-8.6F,.25F,0,0));','b.addOrReplaceChild("bonnet",add(CubeListBuilder.create(),0,-5.7F,-2.8F,-5.9F,11.4F,4.6F,11.8F),PartPose.offsetAndRotation(0,9.5F,-8.1F,.40F,0,0));')
s=s.replace('b.addOrReplaceChild("bonnet_ridge",add(CubeListBuilder.create(),0,-3.7F,-2.6F,-5.8F,7.4F,.6F,11.6F),PartPose.offsetAndRotation(0,9.3F,-8.6F,.25F,0,0));','b.addOrReplaceChild("bonnet_nose",add(CubeListBuilder.create(),0,-4.45F,-1.8F,-2.8F,8.9F,3.8F,5.6F),PartPose.offsetAndRotation(0,11.4F,-14.2F,.19F,0,0));')
s=s.replace('box(b,"nose",0,-4.6F,10.5F,-16.1F,9.2F,3.6F,2.2F);','box(b,"nose",0,-4.6F,11.3F,-16.7F,9.2F,2.9F,2.0F);')
s=s.replace('box(b,"lamp_bezel",8,-4.1F,10.55F,-16.4F,8.2F,2F,.4F);','box(b,"lamp_bezel",8,-4.1F,10.55F,-16.85F,8.2F,2F,.4F);')
s=s.replace('-16.62F,7.3F','-17.02F,7.3F').replace('10.85F,-17.02F','10.85F,-17.02F')
s=s.replace('box(b,"console",8','box(b,"console",0').replace('4,-3.5F,-4F,-.3F,7F,4F,.6F','4,-3.75F,-5F,-.3F,7.5F,5F,.6F')
s=s.replace('0,-.75F,-2F,-5.1F,1.5F,4F,10.2F','0,-.75F,-2.4F,-5.4F,1.5F,4.8F,10.8F')
# all body panel paint metal; material atlas per size instead of sharing one swatch
# extract numeric dimensions from calls, including loop boxes with computed xyz but literal dims
num=r'^-?(?:\d+(?:\.\d*)?|\.\d+)[Ff]?$'
def f(v):return float(v.strip().rstrip('Ff'))
keys=set()
for line in s.splitlines():
 for match in re.finditer(r'\b(?:box|add)\((.*?)\);',line):
  # direct box lines captured; add nested builder calls dealt with below
  pass
 # identify last groups with explicit mat and 6 coordinates, positions may have ternaries
 if 'box(b,' in line:
  for m in re.finditer(r'box\(b,"[^"]+"(?:\+[^,]+)?,(\d+),([^;]+?)\);',line):
   v=m.group(2).split(',')
   if len(v)==6 and all(re.match(num,x.strip()) for x in v[-3:]):keys.add((int(m.group(1)),*(round(f(x)*100) for x in v[-3:])))
 for m in re.finditer(r'add\((?:CubeListBuilder.create\(\)|\w+),(\d+),([^\)]*)\)',line):
  v=m.group(2).split(',')
  if len(v)==6 and all(re.match(num,x.strip()) for x in v[-3:]):keys.add((int(m.group(1)),*(round(f(x)*100) for x in v[-3:])))
print('UV shapes',len(keys))
# retain old swatches as fallback first 192px, allocate unique rectangles beneath
placements={};xx=0;yy=224;row=0
for k in sorted(keys):
 _,w,h,d=k;w,h,d=[math.ceil(z/100) for z in (w,h,d)]
 W=2*(w+d)+4;H=h+d+4
 if xx+W>512:xx=0;yy+=row;row=0
 placements[k]=(xx+1,yy+1);xx+=W;row=max(row,H)
assert yy+row<512,(yy,row)
atlas= A/'textures/entity';basefiles=list(atlas.glob('snowmobile*.png'))
def color_for(im,mat):return im.getpixel(((mat%4)*128+50,(mat//4)*64+20))[:3]
def tint(c,v):return tuple(max(0,min(255,int(a+v))) for a in c)+(255,)
for path in basefiles:
 old=Image.open(path).convert('RGBA');im=Image.new('RGBA',(512,512));im.paste(old,(0,0))
 for k,(x,y) in placements.items():
  mat,w,h,d=k;w,h,d=[max(1,math.ceil(z/100)) for z in (w,h,d)]
  c=color_for(old,mat)
  # broad body paint uses strong dark/light bevels plus seam/rivets; only metal mounts silver
  if mat==0:
   c=tuple(int(v*.90+12) for v in c)
  if mat==5:c=(133,139,145)
  if mat==3:c=(65,72,78)
  if mat==4:c=(50,76,85)
  if mat in (1,2,8):c=tuple(int(v*.82) for v in c)
  draw=ImageDraw.Draw(im)
  rects=[(x+d,y,w,d,13),(x+d+w,y,w,d,-15),(x,y+d,d,h,-10),(x+d,y+d,w,h,4),(x+d+w,y+d,d,h,-5),(x+2*d+w,y+d,w,h,-3)]
  for u,v,ww,hh,light in rects:
   for j in range(hh):
    for i in range(ww):
     shade=light+round(10*(.5-j/max(1,hh-1)))+(4 if i==0 or j==0 else -6 if i==ww-1 or j==hh-1 else 0)
     if mat==4:shade+=22 if i+j==ww//2 else 0
     im.putpixel((u+i,v+j),tint(c,shade))
   if mat==0 and ww>=5 and hh>=3:
    draw.line((u,v+hh-1,u+ww-1,v+hh-1),fill=tint(c,-29))
    draw.line((u,v,u+ww-1,v),fill=tint(c,22))
    if ww>=9 and hh>=5:
     for i,j in [(1,1),(ww-2,1),(1,hh-2),(ww-2,hh-2)]:draw.point((u+i,v+j),fill=tint(c,-45))
    if ww>=9 and hh>=8:draw.line((u+ww//2,v+2,u+ww//2,v+hh-3),fill=tint(c,-19))
 im.save(path)
# keyed UV table using numeric dimensions (the renderer supplies same geometry dimensions)
cases='\n'.join(f'        UV.put("{m}:{w}:{h}:{d}",new int[]{{{x},{y}}});' for (m,w,h,d),(x,y) in placements.items())
s=s.replace('LayerDefinition.create(mesh,512,192)','LayerDefinition.create(mesh,512,512)')
s=s.replace('    private static CubeListBuilder add(',f'''    private static final java.util.Map<String,int[]> UV=new java.util.HashMap<>();
    static {{
{cases}
    }}
    private static CubeListBuilder add(''')
s=s.replace('return c.texOffs((mat%4)*128,(mat/4)*64).addBox(x,y,z,w,h,d);','int[] uv=UV.get(mat+":"+Math.round(w*100)+":"+Math.round(h*100)+":"+Math.round(d*100));return c.texOffs(uv==null?(mat%4)*128:uv[0],uv==null?(mat/4)*64:uv[1]).addBox(x,y,z,w,h,d);')
p.write_text(s)
# Cabin: per-face UV atlas, unique panels, safe non-overlap geometry. Read original mesh and remap each quad to a unique tile.
bin=A/'models/entity/cable_cabin.bin';raw=bin.read_bytes();off=4;count=struct.unpack_from('>i',raw,0)[0];batches=[]
for _ in range(count):
 m,door,n=struct.unpack_from('>iii',raw,off);off+=12;vs=[list(struct.unpack_from('>8f',raw,off+32*i)) for i in range(n)];off+=32*n;batches.append((m,door,vs))
# Use per-material atlas packing 512x512 at 16 pixels per world-block, no stretching arbitrary face image.
for m in set(b[0] for b in batches):
 orig=Image.open(atlas/f'cable/m{m}.png').convert('RGBA');c=orig.getpixel((16,16));im=Image.new('RGBA',(512,512));x=y=1;row=0
 for mat,door,vs in batches:
  if mat!=m:continue
  for i in range(0,len(vs),4):
   q=vs[i:i+4];W=max(3,round(math.dist(q[1][:3],q[2][:3])*24));H=max(3,round(math.dist(q[0][:3],q[1][:3])*24))
   if x+W+2>512:x=1;y+=row+2;row=0
   assert y+H+1<512,(m,y,H)
   draw=ImageDraw.Draw(im);nx,ny,nz=q[0][3:6]
   for j in range(H):
    for k in range(W):
     val=round((.5-j/max(1,H-1))*15)+round(ny*9)-round(abs(nx)*3)
     if m==6:
      rgba=(165,200,215,22)
      if k in (0,W-1) or j in (0,H-1):rgba=(173,207,220,85)
      elif (k+j in (W//2,W//2+1)) and j<H*.5:rgba=(213,236,240,40)
     else:rgba=tint(c[:3],val)
     im.putpixel((x+k,y+j),rgba)
   if m in (2,3,7,5) and W>5 and H>4:
    draw.line((x,y,x+W-1,y),fill=tint(c[:3],22));draw.line((x,y+H-1,x+W-1,y+H-1),fill=tint(c[:3],-24))
    if W>10 and H>7:
     for k,j in [(2,2),(W-3,2),(2,H-3),(W-3,H-3)]:
      draw.point((x+k,y+j),fill=tint(c[:3],-45));draw.point((x+k,y+j-1),fill=tint(c[:3],28))
    if m==3 and W>30 and H>8:
     for k in range(16,W-4,16):draw.line((x+k,y+2,x+k,y+H-3),fill=tint(c[:3],-18))
   for vertex,(u,v) in zip(q,[(0,1),(0,0),(1,0),(1,1)]):vertex[6]=(x+.5+u*(W-1))/512;vertex[7]=(y+.5+v*(H-1))/512
   x+=W+2;row=max(row,H)
 im.save(atlas/f'cable/m{m}.png')
with bin.open('wb') as f:
 f.write(struct.pack('>i',len(batches)))
 for m,d,vs in batches:
  f.write(struct.pack('>iii',m,d,len(vs)))
  for v in vs:f.write(struct.pack('>8f',*v))
