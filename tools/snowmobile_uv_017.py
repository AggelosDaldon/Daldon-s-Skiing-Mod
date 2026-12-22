from pathlib import Path
from PIL import Image,ImageDraw
import re,random,math,json,struct
P=Path('.'); J=P/'src/main/java/com/daldon/skiing'; A=P/'src/main/resources/assets/daldonsskiing'
p=J/'client/SnowmobileRenderer.java';s=p.read_text()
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

s=re.sub(r'    static \{\n        UV.put.*?\n    \}', "    static {\n"+cases+"\n    }",s,flags=re.S)
p.write_text(s)
