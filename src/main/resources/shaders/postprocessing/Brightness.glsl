#type vertex
#version 440 core

out vec2 passTextureCoordinates;

void main() {
    vec2 position = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);

    passTextureCoordinates = position;
    gl_Position = vec4(position * 2.0F - 1.0F, 0.0F, 1.0F);
}

#type fragment
#version 440 core

in vec2 passTextureCoordinates;
out vec4 passColor;
uniform sampler2D sceneTexture;
uniform float threshold;

void main() {
    vec3 color = texture(sceneTexture, passTextureCoordinates).rgb;
    float brightness = dot(color, vec3(0.2126F, 0.7152F, 0.0722F));

    passColor = vec4(brightness > threshold ? color : vec3(0.0F), 1.0F);
}