precision highp float;
uniform vec3 metal;
uniform float lighting, paint, stage, time;
varying vec3 p,n;
varying vec2 trim;

float strip(float x,float size,float feather){
    return 1.-smoothstep(size,size+feather,abs(x));
}

vec3 studio(vec3 r){
    float rim=strip(r.y-.62,.056,.125);
    float soffit=strip(r.x+.44,.2,.05)*smoothstep(.24,.55,r.y);
    float port=strip(r.x+.78,.046,.023)*strip(r.y,.28,.22);
    float window=strip(r.y-.1*r.x-.23,.08,.145)*smoothstep(.04,.32,r.x);
    float bounce=strip(r.y+.53,.04,.12);
    vec3 sky=vec3(.025,.041,.068)*(.64+r.y*.45);
    sky+=vec3(1.15,1.36,1.72)*(rim+soffit*.5+port*1.8);
    sky+=vec3(1.72,1.41,1.1)*(window+1.4*bounce*max(.12,-r.x));
    sky+=vec3(.76,.85,1.)*strip(r.y+.16,.004,.055);
    return sky;
}

void main(){
    if(stage>.5){
        float spot=clamp(1.-.37*dot(p.xy,p.xy)+.31*p.y,0.,1.);
        vec3 bg=mix(vec3(.008,.012,.022),vec3(.085,.131,.181),spot*spot*spot);
        gl_FragColor=vec4(bg*lighting,1.);
        return;
    }
    vec3 v=normalize(-p),N=normalize(n),r=reflect(-v,N);
    float fresnel=pow(1.-clamp(dot(N,v),0.,1.),4.);
    float key=.25+.75*max(0.,dot(N,vec3(-.45,.76,.47)));
    float trimMask=smoothstep(.12,.9,trim.y);
    float groove=smoothstep(1.48,1.64,trim.y);
    float end=smoothstep(2.35,2.9,trim.y);
    vec3 base=mix(metal,vec3(.57,.62,.7),trimMask);
    float lacquer=(1.-trimMask)*paint;
    vec3 reflection=studio(normalize(r+p*.017));
    vec3 color=base*base*(.27+.47*lacquer)*key;
    color+=reflection*mix(base,vec3(1.),fresnel)*(.98-.72*lacquer);
    color+=vec3(.32,.45,.68)*fresnel*(.45+.45*N.y);
    color*=1.-.84*groove;
    color=mix(color,vec3(.025,.06,.08)+.09*reflection,end);
    float haze=smoothstep(17.,24.,-p.z);
    color=mix(color,vec3(.004,.007,.012),.79*haze);
    color=1.-exp(-color*lighting*1.36);
    gl_FragColor=vec4(sqrt(color),1.);
}
