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

in vec2 passTextureCoordinates;
out vec4 passColor;
uniform sampler2D sceneTexture;
uniform sampler2D bloomTexture;
uniform float intensity;

void main() {
    vec3 scene = texture(sceneTexture, passTextureCoordinates).rgb;
    vec3 bloom = texture(bloomTexture, passTextureCoordinates).rgb;

    passColor = vec4(scene + bloom * intensity, 1.0F);
}