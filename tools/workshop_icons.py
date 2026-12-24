"""Original 32x32 Minecraft workshop item sprites (transparent backgrounds)."""
from PIL import Image,ImageDraw
from pathlib import Path
out=Path('src/main/resources/assets/daldonsskiing/textures/item')
def save(n,paint):
 im=Image.new('RGBA',(32,32),(0,0,0,0));paint(ImageDraw.Draw(im));im.save(out/(n+'.png'))
def box(d,x,y,w,h,top,face,side,outline='#253137'):
 d.polygon([(x,y+3),(x+5,y),(x+w,y),(x+w+4,y+3),(x+w+4,y+h),(x+w,y+h+3),(x,y+h+3)],fill=outline)
 d.polygon([(x+1,y+4),(x+5,y+1),(x+w-1,y+1),(x+w+3,y+4)],fill=top)
 d.rectangle((x+1,y+5,x+w-1,y+h+2),fill=face)
 d.polygon([(x+w,y+5),(x+w+3,y+4),(x+w+3,y+h-1),(x+w,y+h+2)],fill=side)
def respray(d):
 box(d,3,13,20,13,'#c7cac5','#a1b1b1','#677578')
 d.rectangle((5,21,21,24),fill='#536a71');d.rectangle((11,18,14,20),fill='#e9cd7d')
 d.polygon([(8,3),(18,3),(20,5),(20,15),(12,15),(10,12),(6,12),(6,7)],fill='#243337')
 d.polygon([(8,4),(17,4),(19,6),(19,10),(8,10),(7,8)],fill='#bccecc')
 d.rectangle((12,10,16,14),fill='#78908e');d.rectangle((13,4,16,7),fill='#dce7dc')
 d.rectangle((20,6,23,8),fill='#415158');d.rectangle((24,6,25,7),fill='#d5dfbf')
 d.point((27,5),fill='#d5dfbf');d.point((29,7),fill='#d5dfbf');d.point((28,9),fill='#d5dfbf')
def mechanics(d):
 d.rectangle((10,7,20,10),fill='#222c31');d.rectangle((11,6,19,7),fill='#a8b0af');d.rectangle((12,8,18,10),fill='#59666b')
 box(d,3,11,22,15,'#b67c54','#90502f','#663b2d')
 d.rectangle((4,16,24,17),fill='#613c2c');d.rectangle((12,15,16,19),fill='#bfc9c7');d.rectangle((13,16,15,18),fill='#66777a')
 # Silver wrench stenciled on front.
 d.polygon([(7,23),(8,21),(10,21),(10,22),(11,22),(17,20),(19,18),(22,18),(22,20),(20,20),(19,22),(17,22),(11,25),(8,25)],fill='#b4c6c5')
 d.point((8,24),fill='#3a4b4c');d.point((9,24),fill='#3a4b4c')
def bulbs(d):
 box(d,4,13,20,14,'#525e63','#32484d','#263337')
 d.rectangle((6,16,22,24),fill='#273739');d.rectangle((8,24,22,26),fill='#66757a')
 for x in (8,18):
  d.polygon([(x-2,7),(x-1,4),(x+2,3),(x+5,4),(x+6,7),(x+5,12),(x+3,15),(x-1,15),(x-2,12)],fill='#415254')
  d.polygon([(x-1,7),(x,5),(x+3,4),(x+4,6),(x+5,8),(x+4,12),(x+2,14),(x,13),(x-1,11)],fill='#d4e4cc')
  d.rectangle((x+1,7,x+2,12),fill='#fff5bd');d.rectangle((x-1,14,x+4,18),fill='#aab8b8')
  d.rectangle((x-1,16,x+4,17),fill='#667477');d.rectangle((x+1,19,x+2,21),fill='#d3ab64')
save('vehicle_respray_kit',respray);save('mechanics_kit',mechanics);save('advanced_light_bulbs',bulbs)
