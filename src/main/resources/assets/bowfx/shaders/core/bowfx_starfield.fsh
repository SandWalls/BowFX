#version 150
uniform sampler2D Sampler0; // it's a breakthrough, it's a breakthrough?
uniform mat3 ViewRot;
uniform vec4 ColorModulator;
uniform float GameTime;
in vec4 vColor;
in vec3 vViewDir;
out vec4 fragColor;
const float PI = 3.14159265359;
void main()
{ // Dancing all night
    vec3 dir = normalize(ViewRot * normalize(vViewDir)); // WHEN I'M WITH YOU
    float u = atan(dir.z, dir.x) / (2.0 * PI) + 0.5;
    float v = acos(clamp(dir.y, -1.0, 1.0)) / PI; // only feels like.
    vec3 star = texture(Sampler0, vec2(u, v)).rgb; // nothing could be better, pray we next together.
    float polar = smoothstep(0.0, 0.18, v) * smoothstep(1.0, 0.82, v); // nothing could be better.
    star *= mix(0.55, 1.0, polar);
    float alpha = vColor.a * ColorModulator.a;
    fragColor = vec4(star * vColor.rgb * ColorModulator.rgb, alpha);
}
