package io.github.crruley.nexus.graphics;

import static org.lwjgl.opengl.GL33.*;

public enum ColorFormat {

    R8,
    RG8,
    RGB8,
    RGBA8,
    R16F,
    RG16F,
    RGB16F,
    RGBA16F,
    R32F,
    RG32F,
    RGB32F,
    RGBA32F;

    public int getOpenGLType() {
        return switch (this) {
            case R8      -> GL_R8;
            case RG8     -> GL_RG8;
            case RGB8    -> GL_RGB8;
            case RGBA8   -> GL_RGBA8;
            case R16F    -> GL_R16F;
            case RG16F   -> GL_RG16F;
            case RGB16F  -> GL_RGB16F;
            case RGBA16F -> GL_RGBA16F;
            case R32F    -> GL_R32F;
            case RG32F   -> GL_RG32F;
            case RGB32F  -> GL_RGB32F;
            case RGBA32F -> GL_RGBA32F;
        };
    }

    public int getOpenGLFormat() {
        return switch (this) {
            case R8, R16F, R32F          -> GL_RED;
            case RG8, RG16F, RG32F       -> GL_RG;
            case RGB8, RGB16F, RGB32F    -> GL_RGB;
            case RGBA8, RGBA16F, RGBA32F -> GL_RGBA;
        };
    }

    public int getOpenGLDataType() {
        return switch (this) {
            case R8, RG8, RGB8, RGBA8         -> GL_UNSIGNED_BYTE;
            case R16F, RG16F, RGB16F, RGBA16F -> GL_HALF_FLOAT;
            case R32F, RG32F, RGB32F, RGBA32F -> GL_FLOAT;
        };
    }

}