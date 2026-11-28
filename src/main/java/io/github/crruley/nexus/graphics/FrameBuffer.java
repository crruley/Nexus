package io.github.crruley.nexus.graphics;

import static org.lwjgl.opengl.GL33.*;

public class FrameBuffer {

    private int width;
    private int height;
    private int handle;
    private int colorAttachment;
    private int depthAttachment;

    public FrameBuffer(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("FrameBuffer dimensions must be greater than zero!");
        }

        this.width = width;
        this.height = height;

        create();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getHandle() {
        return handle;
    }

    public int getColorAttachment() {
        return colorAttachment;
    }

    public int getDepthAttachment() {
        return depthAttachment;
    }

    public void bind() {
        glBindBuffer(GL_FRAMEBUFFER, handle);
    }

    public void unbind() {
        glBindBuffer(GL_FRAMEBUFFER, 0);
    }

    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("FrameBuffer dimensions must be greater than zero!");
        }
        if (width == this.width && height == this.height) {
            return;
        }

        this.width = width;
        this.height = height;

        create();
    }

    private void create() {
        handle = glGenBuffers();

        bind();

        colorAttachment = glGenTextures();

        glBindTexture(GL_TEXTURE_2D, colorAttachment);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, width, height, 0, GL_RGBA, GL_UNSIGNED_BYTE, 0L);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

        depthAttachment = glGenRenderbuffers();

        glBindRenderbuffer(GL_RENDERBUFFER, depthAttachment);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH24_STENCIL8, width, height);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_STENCIL_ATTACHMENT, GL_RENDERBUFFER, depthAttachment);

        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("FrameBuffer is not complete!");
        }

        glBindRenderbuffer(GL_RENDERBUFFER, 0);
        glBindTexture(GL_TEXTURE_2D, 0);
        unbind();
    }

    public void delete() {
        glDeleteRenderbuffers(depthAttachment);
        glDeleteTextures(colorAttachment);
        glDeleteFramebuffers(handle);
    }

}