#version 150
uniform sampler2D SceneSampler;
uniform sampler2D DepthSampler;
uniform mat4 InverseViewProjection;
uniform int LightCount;
uniform vec4 LightPosition0;
uniform vec4 LightDirection0;
uniform vec4 LightColor0;
uniform vec4 LightPosition1;
uniform vec4 LightDirection1;
uniform vec4 LightColor1;
uniform vec4 LightPosition2;
uniform vec4 LightDirection2;
uniform vec4 LightColor2;
uniform vec4 LightPosition3;
uniform vec4 LightDirection3;
uniform vec4 LightColor3;
uniform vec4 LightPosition4;
uniform vec4 LightDirection4;
uniform vec4 LightColor4;
uniform vec4 LightPosition5;
uniform vec4 LightDirection5;
uniform vec4 LightColor5;
uniform vec4 LightPosition6;
uniform vec4 LightDirection6;
uniform vec4 LightColor6;
uniform vec4 LightPosition7;
uniform vec4 LightDirection7;
uniform vec4 LightColor7;
uniform vec4 LightPosition8;
uniform vec4 LightDirection8;
uniform vec4 LightColor8;
uniform vec4 LightPosition9;
uniform vec4 LightDirection9;
uniform vec4 LightColor9;
uniform vec4 LightPosition10;
uniform vec4 LightDirection10;
uniform vec4 LightColor10;
uniform vec4 LightPosition11;
uniform vec4 LightDirection11;
uniform vec4 LightColor11;

uniform float Atmosphere;
in vec2 texCoord;
out vec4 fragColor;
vec3 positionAt(vec2 uv,float depth){
    vec4 world=InverseViewProjection*vec4(uv*2.0-1.0,depth*2.0-1.0,1.0);
    return world.xyz/max(abs(world.w),0.00001)*sign(world.w);
}
// Camera ray against a finite soft cone. Solve the axial slab and the
// quadratic radial inequality so narrow beams remain visible from a distance.
bool coneInterval(vec3 ray,vec3 origin,vec3 axis,float angleCos,float range,float sceneEnd,out vec2 interval){
    vec3 rel=-origin;
    float h0=dot(rel,axis), hd=dot(ray,axis);
    float lo=0.03, hi=sceneEnd;
    if(abs(hd)<0.00001){
        if(h0<0.0||h0>range)return false;
    }else{
        float a=-h0/hd,b=(range-h0)/hd;
        lo=max(lo,min(a,b));hi=min(hi,max(a,b));
    }
    if(hi<=lo)return false;
    float k=sqrt(max(0.0,1.0-angleCos*angleCos))/max(0.001,angleCos);
    float lens=0.075+k*h0, slope=k*hd;
    float A=1.0-hd*hd-slope*slope;
    float B=2.0*(dot(rel,ray)-h0*hd-lens*slope);
    float C=dot(rel,rel)-h0*h0-lens*lens;
    if(abs(A)<0.00001){
        if(abs(B)<0.00001){if(C>0.0)return false;}
        else if(B>0.0)hi=min(hi,-C/B);else lo=max(lo,-C/B);
    }else{
        float det=B*B-4.0*A*C;
        if(det<0.0){if(A>0.0)return false;}
        else{
            float d=sqrt(max(det,0.0)),a=(-B-d)/(2.0*A),b=(-B+d)/(2.0*A);
            float nearRoot=min(a,b),farRoot=max(a,b);
            if(A>0.0){lo=max(lo,nearRoot);hi=min(hi,farRoot);}
            else{
                // Within the cone's axial slab only a single connected interval
                // can be valid. Select the nonempty branch.
                float left=min(hi,nearRoot),right=max(lo,farRoot);
                if(left-lo>=hi-right)hi=left;else lo=right;
            }
        }
    }
    interval=vec2(lo,hi);
    return hi>lo+0.001;
}
float coneWeight(vec3 delta,vec3 axis,float c){
    float len=length(delta);
    if(len<0.001)return 1.0;
    float angle=dot(delta/len,axis);
    return smoothstep(c,mix(c,1.0,0.76),angle);
}
void main(){
    vec4 base=texture(SceneSampler,texCoord);
    if(LightCount==0){fragColor=base;return;}
    float depth=texture(DepthSampler,texCoord).r;
    bool sky=depth>=0.999999;
    vec3 surface=positionAt(texCoord,min(depth,0.999999));
    vec3 ray=normalize(positionAt(texCoord,0.9998));
    float sceneEnd=sky?240.0:min(240.0,length(surface));
    vec3 dx=dFdx(surface),dy=dFdy(surface);
    vec3 cn=cross(dx,dy);
    vec3 normal=length(cn)>0.000001?normalize(cn):vec3(0,1,0);
    if(dot(normal,-surface)<0.0)normal=-normal;
    vec4 position[12]=vec4[12](LightPosition0,LightPosition1,LightPosition2,LightPosition3,LightPosition4,LightPosition5,LightPosition6,LightPosition7,LightPosition8,LightPosition9,LightPosition10,LightPosition11);
    vec4 direction[12]=vec4[12](LightDirection0,LightDirection1,LightDirection2,LightDirection3,LightDirection4,LightDirection5,LightDirection6,LightDirection7,LightDirection8,LightDirection9,LightDirection10,LightDirection11);
    vec4 color[12]=vec4[12](LightColor0,LightColor1,LightColor2,LightColor3,LightColor4,LightColor5,LightColor6,LightColor7,LightColor8,LightColor9,LightColor10,LightColor11);


    vec3 illumination=vec3(0.0),scatter=vec3(0.0);
    for(int i=0;i<12;i++){
        if(i>=LightCount)break;
        vec3 origin=position[i].xyz,axis=normalize(direction[i].xyz);
        float range=position[i].w,c=direction[i].w;
        vec3 delta=surface-origin;
        float dist=length(delta);
        // Strong textured surface illumination, with a bright core and feathered edges.
        if(!sky&&dist<range&&dist>0.04){
            float cone=coneWeight(delta,axis,c);
            float falloff=pow(max(0.0,1.0-dist/range),0.85);
            float diffuse=0.45+0.55*max(0.0,dot(normal,-delta/dist));
            illumination+=color[i].rgb*color[i].a*cone*falloff*diffuse;
        }
        // Depth-limited light scattering, including sky pixels. Nothing is written
        // to the world depth buffer; terrain in front of the light occludes it.
        vec2 span;
        if(range>5.0&&coneInterval(ray,origin,axis,c,range,sceneEnd,span)){
            float stepSize=(span.y-span.x)/10.0;
            float density=0.0;
            for(int j=0;j<10;j++){
                float t=span.x+(float(j)+0.5)*stepSize;
                vec3 q=ray*t-origin;
                float h=dot(q,axis);
                float fade=pow(max(0.0,1.0-h/range),1.7);
                float shoulder=coneWeight(q,axis,c);
                // stronger near the lens, no hard end cap.
                float nearBoost=0.55+0.45*exp(-h/5.0);
                density+=shoulder*fade*nearBoost*stepSize;
            }
            float phase=0.65+0.35*pow(max(0.0,dot(-ray,axis)),2.0);
            scatter+=color[i].rgb*color[i].a*density*Atmosphere*0.095*phase;
        }
        // A small angular lens halo remains legible from far away without
        // turning the entire vehicle into an unoccluded glowing sprite.
        float along=dot(origin,ray);
        if(along>0.0&&along<sceneEnd+0.45){
            float perp=length(origin-ray*along);
            float radius=0.085+along*0.0035;
            float facing=max(0.0,dot(axis,-ray));
            float glow=exp(-2.2*perp*perp/(radius*radius))*pow(facing,0.65);
            scatter+=color[i].rgb*color[i].a*glow*0.40;
        }
    }
    vec3 lit=base.rgb+(1.0-base.rgb)*min(vec3(1.0),max(base.rgb*2.4,vec3(0.24)))*(1.0-exp(-illumination*1.65));
    // Optical scattering is additive and soft at the edges, including against
    // dark sky; the texture beneath remains visible.
    vec3 result=lit+(1.0-lit)*(1.0-exp(-scatter));
    fragColor=vec4(clamp(result,0.0,1.0),base.a);
}
