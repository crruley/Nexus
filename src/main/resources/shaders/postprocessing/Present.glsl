#type vertex
#version 440 core

out vec2 passTexcoord;

void main() {
    const vec2 positions[3] = vec2[3](vec2(-1.0F, -1.0F), vec2( 3.0F, -1.0F), vec2(-1.0F,  3.0F));
    vec2 position = positions[gl_VertexID];

    passTexcoord = position * 0.5F + 0.5F;
    gl_Position = vec4(position, 0.0F, 1.0F);
}

#type fragment
#version 440 core

in vec2 passTexcoord;
out vec4 passColor;
uniform sampler2D txr;

void main() {
    passColor = texture(txr, passTexcoord);
}