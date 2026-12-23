"""Generate original pixel-art route and expedition decals. Restart from the
first 15 decals so original world saves retain their pattern indices."""
from PIL import Image,ImageDraw
from pathlib import Path
p=Path('src/main/resources/assets/daldonsskiing/expedition/livery_symbols.png')
old=Image.open(p).convert('RGBA')
atlas=Image.new('RGBA',(512,448))
for i in range(15):
 t=old.crop((i%4*128,i//4*64,i%4*128+128,i//4*64+64))
 # Hard pixel edges, 2 atlas texels per source pixel.
 t=t.resize((64,32),Image.Resampling.NEAREST).resize((128,64),Image.Resampling.NEAREST)
 atlas.paste(t,(i%4*128,i//4*64))
white=(255,255,255,255);clear=(0,0,0,0)
def tile(i,fn):
 im=Image.new('RGBA',(32,16));d=ImageDraw.Draw(im);fn(d)
 atlas.paste(im.resize((128,64),Image.Resampling.NEAREST),(i%4*128,i//4*64))
def ppoly(d,pts):d.polygon(pts,fill=white)
def line(d,pts,w=1):d.line(pts,fill=white,width=w)
def tree(d,x,y,h):
 for a in range(h-2):
  r=min(3,a//2+1);d.rectangle((x-r,y+a,x+r,y+a),fill=white)
 d.rectangle((x-1,y+h-2,x+1,y+h),fill=white)
def ridge(d,pts,w=2):line(d,pts,w)
def stripe(d):d.rectangle((1,7,30,8),fill=white)
def ranger(d):
 tree(d,7,3,9);tree(d,16,1,11);tree(d,25,4,8)
 line(d,[(3,14),(28,14)],1)
def north(d):
 # angular north arrow with negative space, two side ticks
 ppoly(d,[(16,0),(23,11),(18,9),(16,15),(14,9),(9,11)])
 d.polygon([(16,4),(18,10),(16,8),(14,10)],fill=clear)
 line(d,[(2,7),(7,7)],2);line(d,[(25,7),(30,7)],2)
def expedition(d):
 # snowy mountain silhouette, sun and parallel trail lines
 ppoly(d,[(1,12),(9,3),(13,8),(20,1),(31,12)])
 ppoly(d,[(2,14),(30,14),(28,15),(4,15)])
 d.polygon([(20,1),(24,6),(21,5),(19,7),(17,5)],fill=clear)
 d.polygon([(9,3),(12,7),(9,6),(7,8)],fill=clear)
def northern(d):
 ridge(d,[(0,10),(5,5),(8,7),(13,1),(19,8),(22,5),(31,12)])
 line(d,[(1,14),(30,14)])
def badge(d):
 line(d,[(7,1),(24,1),(26,4),(26,10),(16,15),(5,10),(5,4),(7,1)],1)
 ppoly(d,[(7,10),(13,3),(17,8),(20,5),(24,10)])
def trailcompass(d):
 line(d,[(2,8),(9,8),(14,3),(16,0),(19,5),(23,8),(30,8)],2)
 ppoly(d,[(16,4),(19,8),(16,13),(13,8)])
def horizon(d):
 for x,y,h in ((3,7,6),(8,4,9),(15,1,12),(22,5,8),(28,7,6)):tree(d,x,y,h)
 line(d,[(0,15),(31,15)])
def summitstrip(d):
 ppoly(d,[(0,12),(8,12),(17,2),(24,12),(31,12),(31,14),(0,14)])
 line(d,[(0,9),(6,9)],1);line(d,[(26,9),(31,9)],1)
def nordic(d):
 line(d,[(16,0),(23,4),(23,10),(16,15),(9,10),(9,4),(16,0)],2)
 tree(d,16,3,8)
 line(d,[(0,8),(6,8)],1);line(d,[(25,8),(31,8)],1)
def arrows(d):
 for x in (2,11,20):ppoly(d,[(x,2),(x+3,2),(x+9,8),(x+3,14),(x,14),(x+5,8)])
def arctic(d):
 # broad mountain & small pine graphic over ground
 ppoly(d,[(0,13),(8,3),(16,13)]);d.polygon([(8,3),(11,7),(8,6),(6,8)],fill=clear)
 tree(d,21,3,10);tree(d,28,7,6);line(d,[(1,15),(30,15)])
def twin(d):
 d.rectangle((1,5,30,6),fill=white);d.rectangle((1,9,30,10),fill=white)
for i,f in enumerate((stripe,ranger,north,expedition,northern,badge,trailcompass,horizon,summitstrip,nordic,arrows,arctic,twin),15):tile(i,f)
assert all(atlas.crop((i%4*128,i//4*64,i%4*128+128,i//4*64+64)).getbbox() for i in range(1,28))
atlas.save(p)
print('27 selectable pixel-art decals; atlas',atlas.size)
