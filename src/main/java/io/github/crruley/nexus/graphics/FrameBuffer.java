package io.github.crruley.nexus.graphics;

import static org.lwjgl.opengl.GL30.*;

public class FrameBuffer {

    private int width;
    private int height;
    private final boolean depthEnabled;
    private final ColorFormat colorFormat;

    private int handle;
    private int depthAttachment;
    private int colorAttachment;

    public FrameBuffer(int width, int height)
    {
        this(width, height, ColorFormat.RGBA8, true);
    }

    public FrameBuffer(int width, int height, ColorFormat colorFormat, boolean depthEnabled) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("FrameBuffer dimensions must be greater than zero!");
        }

        this.width = width;
        this.height = height;
        this.colorFormat = colorFormat;
        this.depthEnabled = depthEnabled;

        create();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isDepthEnabled() {
        return depthEnabled;
    }

    public ColorFormat getColorFormat() {
        return colorFormat;
    }

    public int getHandle() {
        return handle;
    }

    public int getDepthAttachment() {
        return depthAttachment;
    }

    public int getColorAttachment() {
        return colorAttachment;
    }

    public void bind() {
        glBindFramebuffer(GL_FRAMEBUFFER, handle);
    }

    public void unbind() {
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("FrameBuffer dimensions must be greater than zero!");
        }
        if (width == this.width && height == this.height) {
            return;
        }

        delete();

        this.width = width;
        this.height = height;

        create();
    }

    private void create() {
        handle = glGenFramebuffers();

        bind();

        if (depthEnabled) {
            depthAttachment = glGenRenderbuffers();

            glBindRenderbuffer(GL_RENDERBUFFER, depthAttachment);
            glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH24_STENCIL8, width, height);
            glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_STENCIL_ATTACHMENT, GL_RENDERBUFFER, depthAttachment);
        }

        colorAttachment = glGenTextures();

        glBindTexture(GL_TEXTURE_2D, colorAttachment);
        glTexImage2D(GL_TEXTURE_2D, 0, colorFormat.getOpenGLType(), width, height, 0,
                colorFormat.getOpenGLFormat(), colorFormat.getOpenGLDataType(), 0L);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, colorAttachment, 0);

        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("FrameBuffer is not complete!");
        }

        glBindTexture(GL_TEXTURE_2D, 0);
        glBindRenderbuffer(GL_RENDERBUFFER, 0);
        unbind();
    }

    public void delete() {
        glDeleteTextures(colorAttachment);
        glDeleteRenderbuffers(depthAttachment);
        glDeleteFramebuffers(handle);

        colorAttachment = 0;
        depthAttachment = 0;
        handle = 0;
    }

}