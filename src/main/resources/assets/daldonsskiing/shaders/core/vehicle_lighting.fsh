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

in vec2 texCoord;
out vec4 fragColor;
vec3 positionAt(vec2 uv,float depth){
    vec4 world=InverseViewProjection*vec4(uv*2.0-1.0,depth*2.0-1.0,1.0);
    return world.xyz/max(abs(world.w),0.00001)*sign(world.w);
}
void main(){
    vec4 base=texture(SceneSampler,texCoord);
    float depth=texture(DepthSampler,texCoord).r;
    if(depth>=0.999999||LightCount==0){fragColor=base;return;}
    vec3 surface=positionAt(texCoord,depth);
    vec3 dx=dFdx(surface),dy=dFdy(surface);
    vec3 crossNormal=cross(dx,dy);
    float nlen=length(crossNormal);
    vec3 normal=nlen>0.000001?crossNormal/nlen:vec3(0.0,1.0,0.0);
    if(dot(normal,-surface)<0.0)normal=-normal;
    vec4 position[12]=vec4[12](LightPosition0,LightPosition1,LightPosition2,LightPosition3,LightPosition4,LightPosition5,LightPosition6,LightPosition7,LightPosition8,LightPosition9,LightPosition10,LightPosition11);
    vec4 direction[12]=vec4[12](LightDirection0,LightDirection1,LightDirection2,LightDirection3,LightDirection4,LightDirection5,LightDirection6,LightDirection7,LightDirection8,LightDirection9,LightDirection10,LightDirection11);
    vec4 color[12]=vec4[12](LightColor0,LightColor1,LightColor2,LightColor3,LightColor4,LightColor5,LightColor6,LightColor7,LightColor8,LightColor9,LightColor10,LightColor11);

    vec3 illumination=vec3(0.0);
    for(int i=0;i<12;i++){
        if(i>=LightCount)break;
        vec3 delta=surface-position[i].xyz;
        float dist=length(delta);
        float range=position[i].w;
        if(dist>range||dist<0.08)continue;
        vec3 ray=delta/dist;
        float cosAngle=dot(ray,direction[i].xyz);
        float cone=smoothstep(direction[i].w,min(0.9999,direction[i].w+0.075),cosAngle);
        if(cone<=0.0)continue;
        float remaining=max(0.0,1.0-dist/range);
        float falloff=remaining*(0.6+0.4*remaining);
        float diffuse=0.36+0.64*max(0.0,dot(normal,-ray));
        illumination+=color[i].rgb*color[i].a*cone*falloff*diffuse;
    }
    // Preserve the existing texture, night color, and atmosphere. Soft clipping
    // avoids a blown-out white rectangle when several lamps overlap.
    vec3 tint=1.0-exp(-illumination*1.10);
    vec3 lifted=base.rgb+(1.0-base.rgb)*max(base.rgb,vec3(0.22))*tint;
    fragColor=vec4(clamp(lifted,0.0,1.0),base.a);
}
