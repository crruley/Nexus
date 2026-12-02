#type vertex
#version 440 core

out vec2 passTexcoord;

void main() {
    vec2 position = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);

    passTexcoord = position;
    gl_Position = vec4(position * 2.0 - 1.0, 0.0, 1.0);
}

#type fragment
#version 440 core

in vec2 passTexcoord;
out vec4 passColor;
uniform sampler2D sceneTxr;
uniform sampler2D bloomTxr;
uniform float intensity;

void main() {
    vec3 scene = texture(sceneTxr, passTexcoord).rgb;
    vec3 bloom = texture(bloomTxr, passTexcoord).rgb;

    passColor = vec4(scene + bloom * intensity, 1.0F);
}