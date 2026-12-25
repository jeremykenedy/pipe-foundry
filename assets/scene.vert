uniform float aspect, time, drift, stage;
attribute vec3 position, normal;
attribute vec2 detail;
varying vec3 n, p;
varying vec2 trim;
void main(){
    trim=detail;
    float y=.13+.21*sin(time*.095)*drift, x=-.09+.14*cos(time*.126)*drift;
    mat3 yaw=mat3(cos(y),0.,-sin(y),0.,1.,0.,sin(y),0.,cos(y));
    mat3 pitch=mat3(1.,0.,0.,0.,cos(x),sin(x),0.,-sin(x),cos(x));
    p=pitch*yaw*position;
    n=pitch*yaw*normal;
    p.z-=20.;
    float z=-p.z;
    float focal=3.38*min(1.,aspect/1.77778);
    gl_Position=vec4(p.xy*focal/vec2(aspect,1.),1.8*z-35.,z);
    if(stage>.5){
        p=vec3(position.xy,0.);
        gl_Position=vec4(p,1.);
    }
}
