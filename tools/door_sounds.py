"""Original heavy steel vehicle door/gate sounds: transient-rich latch and panel impacts."""
import numpy as np,subprocess,wave,io,json
from pathlib import Path
root=Path('src/main/resources/assets/daldonsskiing')
out=root/'sounds/pickup';sr=44100
def sound(kind,seed):
 rng=np.random.default_rng(seed);gate=kind.startswith('gate');close=kind.endswith('close')
 n=int(sr*(.72 if gate else .59));mix=np.zeros(n)
 pitch=rng.uniform(.96,1.04)
 def noiseband(m,lo,hi):
  a=rng.normal(size=m);f=np.fft.rfftfreq(m,1/sr)
  H=(f/np.maximum(f+lo,1e-8))**2*np.exp(-(f/hi)**2)
  a=np.fft.irfft(np.fft.rfft(a)*H,m)
  return a/max(1e-8,np.std(a))
 def transient(at,amp,lo,hi,decay):
  k=int(at*sr);m=n-k;t=np.arange(m)/sr
  env=np.minimum(1,t/.0007)*np.exp(-t/decay)
  mix[k:]+=amp*noiseband(m,lo,hi)*env
 def panel(at,amp,mass=1.0,decay=.065):
  k=int(at*sr);m=n-k;t=np.arange(m)/sr
  # Dense, inharmonic panel modes with rapid damping, excited by a sharp steel impact.
  # Low-frequency body-shell thump is much stronger than the short metal ringing.
  mode_f=[61,94,141,203,277,389,561,737,1029,1490,2100,3180]
  gains=[.30,.26,.23,.17,.13,.12,.08,.065,.044,.026,.014,.010]
  y=np.zeros(m)
  for i,(f,g) in enumerate(zip(mode_f,gains)):
   df=decay/(1+i*.36)
   y+=g*np.sin(2*np.pi*f*pitch*mass*t+rng.uniform(-.3,.3))*np.exp(-t/df)
  y+=.17*noiseband(m,55,450)*np.exp(-t/.031)+.20*noiseband(m,450,4600)*np.exp(-t/.010)
  mix[k:]+=amp*y*np.minimum(1,t/.0005)
 def hinge(at,length,amp):
  k=int(at*sr);m=min(int(length*sr),n-k);t=np.arange(m)/sr
  env=np.sin(np.pi*t/length)**2
  mix[k:k+m]+=amp*env*noiseband(m,150,1800)
 mass=.81 if gate else 1
 if close:
  # Short movement, then a single broad and weighty steel-on-rubber hit.
  hinge(.012,.14 if gate else .11,.027)
  slam=.195 if gate else .155
  panel(slam,1.16,mass,.085 if gate else .066)
  transient(slam,.26,850,5900,.010)
  panel(slam+.009,.55,mass*1.12,.037)
  transient(slam+.018,.16,1500,6500,.013)
  # Latch bolt and shell rattle, distinctly metallic but not a ringing bell.
  for dt,a in ((.035,.13),(.048,.09),(.069,.045)):
   transient(slam+dt,a,850,4200,.008)
 else:
  # A substantial steel latch releases and the door shifts on its hinges.
  panel(.008,.66,mass*1.2,.045);transient(.010,.25,1000,6900,.012)
  transient(.039,.20,550,4500,.014)
  hinge(.065,.19 if gate else .15,.045)
  panel(.24 if gate else .185,.62,mass,.058)
  transient(.25 if gate else .195,.13,750,4500,.015)
 # prevent clipping while retaining an immediate punch
 mix=np.tanh(mix*1.05);mix*=.88/max(.001,np.max(np.abs(mix)));mix[-441:]*=np.linspace(1,0,441)
 b=io.BytesIO()
 with wave.open(b,'wb') as w:w.setparams((1,2,sr,0,'NONE','not compressed'));w.writeframes((mix*32767).astype('<i2').tobytes())
 return b.getvalue()
sounds=json.load(open(root/'sounds.json'))
for i,kind in enumerate(('door_open','door_close','gate_open','gate_close')):
 names=[]
 for v in range(2):
  name=kind+('' if v==0 else '_2');p=out/(name+'.ogg')
  subprocess.run(['ffmpeg','-loglevel','error','-y','-i','pipe:0','-c:a','libvorbis','-q:a','5',str(p)],input=sound(kind,6407+i*19+v),check=True)
  names.append({'name':'daldonsskiing:pickup/'+name,'stream':False})
 sounds['pickup_'+kind]['sounds']=names
(root/'sounds.json').write_text(json.dumps(sounds,indent=2)+'\n')
