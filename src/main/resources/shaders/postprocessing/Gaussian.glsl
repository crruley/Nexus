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
uniform sampler2D txr;
uniform bool horizontal;
const float weights[5] = float[](0.227027, 0.1945946, 0.1216216, 0.054054, 0.016216);

void main() {
    vec2 texelSize = 1.0 / vec2(textureSize(txr, 0));
    vec2 direction = horizontal ? vec2(texelSize.x, 0.0) : vec2(0.0, texelSize.y);
    vec3 color = texture(txr, passTexcoord).rgb * weights[0];

    for (int i = 1; i < 5; i++) {
        vec2 offset = direction * float(i);

        color += texture(txr, passTexcoord + offset).rgb * weights[i];
        color += texture(txr, passTexcoord - offset).rgb * weights[i];
    }

    passColor = vec4(color, 1.0);
}