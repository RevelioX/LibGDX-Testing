#ifdef GL_ES
precision mediump float;
#endif

varying vec4 v_color;
varying vec2 v_texCoords;

uniform sampler2D u_texture;
uniform vec2 u_resolution;
uniform vec2 u_lightPos;   // posición del cubo en pantalla

void main()
{
    vec4 col = texture2D(u_texture, v_texCoords) * v_color;

    vec2 pixelPos = v_texCoords * u_resolution;
    float dist = distance(pixelPos, u_lightPos);

    // radio del aura
    float radius = 140.0;

    // decaimiento suave
    float glowFactor = clamp(1.0 - dist / radius, 0.0, 1.0);
    glowFactor = pow(glowFactor, 2.0); // curva suave

    vec3 glowColor = vec3(1.0, 0.1, 0.1); // naranja fuego

    gl_FragColor = vec4(col.rgb + glowColor * glowFactor * 0.8, 1.0);
}
