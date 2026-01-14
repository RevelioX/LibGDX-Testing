#ifdef GL_ES
    precision mediump float;
#endif

uniform vec3 u_color;
varying vec3 v_normal;
varying vec2 v_texCoord0;

void main() {
    // Iluminación simple basada en normales
    float light = max(dot(normalize(v_normal), vec3(0.0, 1.0, 0.0)), 0.3);
    gl_FragColor = vec4(u_color * light, 1.0);
}
