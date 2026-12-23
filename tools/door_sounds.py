"""Original vehicle-specific latch, hinge and weighted door slam sound effects."""
import numpy as np,subprocess,wave,io,json
from pathlib import Path
root=Path('src/main/resources/assets/daldonsskiing')
out=root/'sounds/pickup';sr=44100
def sound(kind,seed):
 rng=np.random.default_rng(seed);gate=kind.startswith('gate');close=kind.endswith('close')
 n=int(sr*(.77 if gate else .63));mix=np.zeros(n)
 pitch=rng.uniform(.94,1.05)
 def impact(at,amp,freq,decay,noise=.35):
  k=int(at*sr);t=np.arange(n-k)/sr
  f=freq*pitch;rs=rng.normal(size=len(t))
  # band-limited metal snap mixed with damped mass resonance
  hp=np.r_[0,np.diff(rs)];lp=np.convolve(rs,np.ones(15)/15,mode='same')
  shape=np.exp(-t/decay)*(1-np.exp(-t/.0008))
  y=(.56*np.sin(2*np.pi*f*t)+.18*np.sin(2*np.pi*f*1.89*t)+.11*np.sin(2*np.pi*f*3.13*t)+noise*(.60*hp+.60*lp))*shape
  mix[k:]+=amp*y
 def hinge(at,length,amp):
  k=int(at*sr);m=min(int(length*sr),n-k);t=np.arange(m)/sr
  r=rng.normal(size=m);r=np.convolve(r,np.ones(25)/25,mode='same')
  env=np.sin(np.pi*t/max(length,.001))**2
  mix[k:k+m]+=amp*env*(r+.18*np.sin(2*np.pi*(260*t+70*t*t)))
 if close:
  hinge(.012,.24 if gate else .19,.11);impact(.18 if not gate else .23,.22,480,.024,.52)
  slam=.26 if not gate else .33
  impact(slam,1.0,87 if gate else 105,.055,.22)
  impact(slam+.008,.68,228,.025,.75);impact(slam+.034,.24,690,.021,.5)
  impact(slam+.08,.11,115,.060,.18)
 else:
  impact(.012,.54,540,.019,.78);impact(.046,.45,230,.038,.44)
  hinge(.08,.30 if gate else .23,.22);impact(.15,.16,155,.047,.30)
  impact(.37 if gate else .29,.26,175,.033,.28)
 # soft clip, gentle high frequency damping
 mix=np.tanh(mix*1.3);mix*=min(1,.92/(max(abs(mix))+1e-8));mix[-441:]*=np.linspace(1,0,441)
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
