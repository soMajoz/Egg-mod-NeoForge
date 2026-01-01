#version 150

in vec3 Position;
in vec2 UV0;
in vec4 Color;

uniform mat4 ProjMat;
uniform vec2 InSize;
uniform vec2 OutSize;
uniform float Time;

out vec2 texCoord0;
out vec4 vertexColor;

void main() {
    gl_Position = ProjMat * vec4(Position, 1.0);
    texCoord0 = UV0;
    vertexColor = Color;
}

