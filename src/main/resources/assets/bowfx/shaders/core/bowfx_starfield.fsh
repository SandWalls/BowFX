#version 150

uniform sampler2D Sampler0;
uniform mat3 ViewRot;
uniform vec4 ColorModulator;
uniform float GameTime;

in vec4 vColor;
in vec3 vViewDir;

out vec4 fragColor;

const float PI = 3.14159265359;

void main()
{
    // 视图空间方向 -> 世界空间方向
    vec3 dir = normalize(ViewRot * normalize(vViewDir));

    // 等距圆柱投影：这个世界方向决定看星空的哪一块
    float u = atan(dir.z, dir.x) / (2.0 * PI) + 0.5;
    float v = acos(clamp(dir.y, -1.0, 1.0)) / PI;

    vec3 star = texture(Sampler0, vec2(u, v)).rgb;

    // 极区稍微压暗，避免贴图上下边缘被拉得太明显
    float polar = smoothstep(0.0, 0.18, v) * smoothstep(1.0, 0.82, v);
    star *= mix(0.55, 1.0, polar);

    float alpha = vColor.a * ColorModulator.a;
    fragColor = vec4(star * vColor.rgb * ColorModulator.rgb, alpha);
}
