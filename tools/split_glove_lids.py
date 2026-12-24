import gzip,struct,io
from pathlib import Path
ROOT=Path('src/main/resources/assets/daldonsskiing/expedition')
for kind,limits in [('pickup',((-11.75/16,-3.75/16),(18.5/16,20.5/16),(8.25/16,8.5/16))),('jeep',((-10.5/16,-3.5/16),(18.75/16,20.5/16),(7/16,7.25/16)))]:
 p=ROOT/(kind+'.mesh.gz')
 f=io.BytesIO(gzip.decompress(p.read_bytes()));size=struct.unpack('>i',f.read(4))[0]
 groups=[];lid=[]
 for _ in range(size):
  n=struct.unpack('>H',f.read(2))[0];name=f.read(n).decode();material,x,y,z,count=struct.unpack('>Bfffi',f.read(17))
  data=f.read(count*32)
  if name=='interior' and material==0:
   kept=[]
   for k in range(0,len(data),128):
    quad=struct.unpack('>32f',data[k:k+128])
    matches=all(all(lo-1e-5<=quad[i*8+j]+(x,y,z)[j]<=hi+1e-5 for j,(lo,hi) in enumerate(limits)) for i in range(4))
    if matches:
     anchor=((limits[0][0]+limits[0][1])/2,limits[1][0],limits[2][0])
     a=list(quad)
     for i in range(4):
      for j,q in enumerate((x,y,z)):a[i*8+j]+=q-anchor[j]
     lid.append(struct.pack('>32f',*a))
    else:kept.append(data[k:k+128])
   data=b''.join(kept);count=len(data)//32
  groups.append((name,material,x,y,z,count,data))
 if len(lid)!=6:raise RuntimeError(f'{kind}: expected 6 exact glovebox faces, got {len(lid)}')
 groups.append(('glovebox_lid',0,*anchor,len(lid)*4,b''.join(lid)))
 o=io.BytesIO();o.write(struct.pack('>i',len(groups)))
 for name,mat,x,y,z,n,data in groups:
  b=name.encode();o.write(struct.pack('>H',len(b)));o.write(b);o.write(struct.pack('>Bfffi',mat,x,y,z,n));o.write(data)
 p.write_bytes(gzip.compress(o.getvalue(),compresslevel=9,mtime=0));print(kind,len(lid),'exact faces separated')
