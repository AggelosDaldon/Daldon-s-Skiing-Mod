"""Generate original pickup inventory artwork, painted atlas, sounds and recipes."""
from pathlib import Path
import json, subprocess, tempfile, wave
import numpy as np
from PIL import Image, ImageDraw, ImageOps
A=Path("src/main/resources/assets/daldonsskiing")
D=Path("src/main/resources/data/daldonsskiing")
E=A/"textures/entity"
im=Image.open(E/"black_expedition_pickup.png").convert("RGBA")
grey=ImageOps.grayscale(im.convert("RGB"))
# The paint pass applies this neutral luminance only to named painted metal panels;
# the rest of the original atlas stays unchanged in the opaque rendering pass.
g=grey.point(lambda x:min(245,int(105+x*1.65)))
paint=Image.merge("RGBA",(g,g,g,im.getchannel("A")))
paint.save(E/"expedition_pickup_dye.png",optimize=True)
colors={"white":(225,227,221),"orange":(231,126,37),"magenta":(190,71,180),"light_blue":(81,163,211),
"yellow":(231,204,53),"lime":(116,188,42),"pink":(227,136,166),"gray":(75,84,86),"light_gray":(146,151,146),
"cyan":(45,133,145),"purple":(133,60,172),"blue":(61,77,164),"brown":(120,80,54),
"green":(87,113,48),"red":(174,49,42),"black":(45,48,50)}
def dump(path,obj):
 path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(obj,indent=2)+"\n")
def shade(rgb,f):return tuple(max(0,min(255,round(x*f))) for x in rgb)
# Original small orthographic inventory icon: matching silhouette and visual metal details.
def icon(rgb):
 im=Image.new("RGBA",(32,32),(0,0,0,0));d=ImageDraw.Draw(im)
 d.polygon([(2,17),(4,12),(9,10),(10,6),(20,6),(24,12),(29,13),(30,17),(30,24),(2,24)],fill=(23,26,29))
 d.rectangle((3,17,28,21),fill=shade(rgb,.82))
 d.polygon([(9,10),(11,6),(20,6),(23,11),(22,15),(9,15)],fill=shade(rgb,1.12))
 d.polygon([(10,10),(12,7),(15,7),(15,12),(10,12)],fill=(91,120,133))
 d.polygon([(16,7),(19,7),(21,10),(21,12),(16,12)],fill=(67,91,105))
 d.rectangle((3,13,9,16),fill=shade(rgb,1.22));d.rectangle((23,13,29,16),fill=shade(rgb,1.19))
 d.rectangle((24,12,28,14),fill=(34,38,38));d.rectangle((25,11,27,13),fill=(98,107,67))
 d.line((4,16,29,16),fill=shade(rgb,1.35));d.line((15,13,15,20),fill=(29,31,34))
 d.rectangle((19,15,21,15),fill=(149,152,152));d.rectangle((2,16,3,17),fill=(222,218,156))
 d.rectangle((29,17,30,18),fill=(168,48,43));d.line((3,21,29,21),fill=(80,87,88))
 for x in (4,22):
  d.rounded_rectangle((x,19,x+7,27),radius=2,fill=(22,24,25));d.rectangle((x+1,20,x+6,25),fill=(42,45,46))
  d.rectangle((x+2,21,x+5,24),fill=(87,91,91));d.point((x+3,22),fill=(145,152,152))
 return im
lang=json.loads((A/"lang/en_us.json").read_text())
for name,rgb in [("",colors["black"]),*( (k,v) for k,v in colors.items())]:
 item=(name+"_" if name else "")+"expedition_pickup"
 icon(rgb).save(A/"textures/item"/(item+".png"))
 dump(A/"models/item"/(item+".json"),{"parent":"minecraft:item/generated","textures":{"layer0":"daldonsskiing:item/"+item}})
 lang["item.daldonsskiing."+item]=(name.replace("_"," ").title()+" " if name else "")+"Expedition Pickup"
 if name:
  dump(D/"recipes"/(item+".json"),{"type":"minecraft:crafting_shapeless","ingredients":[{"tag":"daldonsskiing:expedition_pickups"},{"item":"minecraft:"+name+"_dye"}],"result":{"item":"daldonsskiing:"+item}})
dump(D/"tags/items/expedition_pickups.json",{"replace":False,"values":["daldonsskiing:expedition_pickup",*["daldonsskiing:"+k+"_expedition_pickup" for k in colors]]})
dump(D/"recipes/expedition_pickup.json",{"type":"minecraft:crafting_shaped","pattern":[" G ","IRI","ILI"],"key":{"G":{"item":"minecraft:glass"},"I":{"item":"minecraft:iron_block"},"R":{"item":"minecraft:redstone_block"},"L":{"item":"minecraft:leather"}},"result":{"item":"daldonsskiing:expedition_pickup"}})
lang["entity.daldonsskiing.expedition_pickup"]="Expedition Pickup"
sounds=json.loads((A/"sounds.json").read_text())
out=A/"sounds/pickup";out.mkdir(parents=True,exist_ok=True)
sr=24000;rng=np.random.default_rng(413)
def save(name,a):
 a=np.asarray(a);a=.85*a/max(.001,np.max(np.abs(a)))
 with tempfile.TemporaryDirectory() as d:
  f=Path(d)/"sound.wav"
  with wave.open(str(f),"wb") as w:w.setparams((1,2,sr,0,"NONE","not compressed"));w.writeframes((a*32767).astype("<i2").tobytes())
  subprocess.run(["ffmpeg","-v","error","-y","-i",str(f),"-c:a","libvorbis","-q:a","4",str(out/(name+".ogg"))],check=True)
def motor(name,freq):
 t=np.arange(sr*2)/sr
 # Fourier combustion pulses and periodic low mechanical rattle, no sampled third-party sound.
 signal=np.zeros_like(t)
 for k in range(1,21):
  signal+=np.sin(2*np.pi*freq*k*t+0.12*k*k)/(k**.85)
 signal*=.68+.17*np.sin(2*np.pi*4*t)+.06*np.sin(2*np.pi*11*t)
 signal+=.13*np.sin(2*np.pi*freq/2*t)+.10*np.sin(2*np.pi*freq*7*t)
 save(name,np.tanh(signal*.85))
motor("engine",32);motor("rev",66)
def effect(name,gate,opening):
 duration=.56 if gate else .34;t=np.arange(int(sr*duration))/sr
 a=np.zeros_like(t)
 pulses=[(.025,.55),(.12,.22)] if opening else [(.045,.23),(.15,.83)]
 if gate:pulses=[(.04,.44),(.24,.56 if opening else 1)]
 for start,amplitude in pulses:
  q=np.maximum(0,t-start);env=(t>=start)*np.exp(-q*(18 if gate else 32))
  f=62 if gate else 104
  a+=amplitude*env*(.8*np.sin(2*np.pi*f*q)+.34*np.sin(2*np.pi*(f*2.7)*q)+.14*rng.normal(size=len(t)))
 a+=.07*np.sin(2*np.pi*(125+45*t)*t)*np.sin(np.pi*t/duration)**2
 save(name,a)
for name,gate,opening in [("door_open",False,True),("door_close",False,False),("gate_open",True,True),("gate_close",True,False)]:effect(name,gate,opening)
for name in ["engine","rev","door_open","door_close","gate_open","gate_close"]:
 key="pickup_"+name;label=key.replace("_"," ").capitalize()
 sounds[key]={"subtitle":"subtitles.daldonsskiing."+key,"sounds":[{"name":"daldonsskiing:pickup/"+name,"stream":False}]}
 lang["subtitles.daldonsskiing."+key]=label
dump(A/"sounds.json",sounds);dump(A/"lang/en_us.json",lang)
