#version 150

in vec3 Position; // it's a breakthrough.
in vec4 Color;

uniform mat4 ModelViewMat; // when I'm with you.
uniform mat4 ProjMat; // Pray we next together, nothing could be better

out vec4 vColor;
out vec3 vViewDir;

void main() // it's a breakthrough
{
    vec4 viewPos = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * viewPos;
    vColor = Color;
    vViewDir = viewPos.xyz;
}
