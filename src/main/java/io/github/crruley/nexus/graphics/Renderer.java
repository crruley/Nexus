package io.github.crruley.nexus.graphics;

import io.github.crruley.nexus.core.Window;
import io.github.crruley.nexus.event.WindowResizeEvent;
import io.github.crruley.nexus.math.Matrix4;
import io.github.crruley.nexus.math.Vector4;
import io.github.crruley.nexus.scene.Camera;
import io.github.crruley.nexus.scene.Entity;
import io.github.crruley.nexus.scene.Light;
import io.github.crruley.nexus.scene.Transform;
import io.github.crruley.signal.core.Bus;
import io.github.crruley.signal.core.Subscribe;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL30.*;

public class Renderer {

    private int width;
    private int height;
    private final Matrix4 viewMatrix;
    private final Matrix4 projectionMatrix;;
    private final FrameBuffer mainFrameBuffer;
    private final FrameBuffer pingFrameBuffer;
    private final FrameBuffer pongFrameBuffer;
    private final FrameBuffer outputFrameBuffer;

    public Renderer(int width, int height, Bus bus) {
        bus.register(this);

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Width and height must be greater than zero!");
        }

        this.width = width;
        this.height = height;
        viewMatrix = new Matrix4();
        projectionMatrix = new Matrix4();
        mainFrameBuffer = new FrameBuffer(width, height, ColorFormat.RGBA16F, true);
        pingFrameBuffer = new FrameBuffer(width, height);
        pongFrameBuffer = new FrameBuffer(width, height);
        outputFrameBuffer = mainFrameBuffer;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setViewport(int x, int y, int width, int height) {
        glViewport(x, y, width, height);
    }

    public void setDepthTesting(boolean depthTesting) {
        if (depthTesting) {
            glEnable(GL_DEPTH_TEST);
        } else {
            glDisable(GL_DEPTH_TEST);
        }
    }

    public void setDepthMask(boolean depthMask) {
        glDepthMask(depthMask);
    }

    public void setFaceCulling(boolean faceCulling) {
        if (faceCulling) {
            glEnable(GL_CULL_FACE);
        } else {
            glDisable(GL_CULL_FACE);
        }
    }

    public void setClearColor(Vector4 color) {
        glClearColor(color.x, color.y, color.z, color.w);
    }

    public void beginScene(Camera camera) {
        mainFrameBuffer.bind();
        setViewport(0, 0, width, height);
        setDepthTesting(true);
        setDepthMask(true);
        setFaceCulling(true);
        clear();

        Transform transform = camera.getTransform();

        viewMatrix.setView(transform.getInterpolatedPosition(), transform.getInterpolatedRotation());
        projectionMatrix.setPerspectiveProjection(width, height, camera.getFieldOfView(), camera.getNearPlane(),
                camera.getFarPlane());
    }

    // TODO Support ECS
    public void draw(ShaderProgram shaderProgram, Entity entity, Light light) {
        shaderProgram.bind();
        shaderProgram.uploadUniform("transformation", entity.getTransform().getTransformationMatrix());
        shaderProgram.uploadUniform("view", viewMatrix);
        shaderProgram.uploadUniform("projection", projectionMatrix);
        shaderProgram.uploadUniform("lightPosition", light.getPosition());
        shaderProgram.uploadUniform("lightColor", light.getColor());

        Mesh mesh = entity.getMesh();
        boolean indexed = mesh.getVertexArray().getIndexBuffer() != null;

        mesh.bind();

        for (var subMesh : mesh.getSubMeshes()) {
            Material material = subMesh.getMaterial();
            Texture texture = material.getTexture();
            boolean textured = texture != null;

            shaderProgram.uploadUniform("ambientColor", material.getAmbientColor());
            shaderProgram.uploadUniform("diffuseColor", material.getDiffuseColor());
            shaderProgram.uploadUniform("specularColor", material.getSpecularColor());
            shaderProgram.uploadUniform("shininess", material.getShininess());
            shaderProgram.uploadUniform("textured", textured);

            if (textured) {
                glActiveTexture(GL_TEXTURE0);
                shaderProgram.uploadUniform("txr", 0);
                texture.bind();
            }

            if (indexed) {
                glDrawElements(GL_TRIANGLES, subMesh.getIndexCount(), GL_UNSIGNED_INT,
                        (long) subMesh.getIndexOffset() * Integer.BYTES);
            } else {
                glDrawArrays(GL_TRIANGLES, 0, subMesh.getVertexCount());
            }

            if (textured) {
                texture.unbind();
            }
        }

        mesh.unbind();
        shaderProgram.unbind();
    }

    public void drawPoints(ShaderProgram shaderProgram, Mesh mesh) {
        shaderProgram.bind();
        shaderProgram.uploadUniform("view", viewMatrix);
        shaderProgram.uploadUniform("projection", projectionMatrix);

        boolean indexed = mesh.getVertexArray().getIndexBuffer() != null;

        mesh.bind();

        for (var subMesh : mesh.getSubMeshes()) {
            if (indexed) {
                glDrawElements(GL_POINTS, subMesh.getIndexCount(), GL_UNSIGNED_INT,
                        (long) subMesh.getIndexOffset() * Integer.BYTES);
            } else {
                glDrawArrays(GL_POINTS, 0, subMesh.getVertexCount());
            }
        }

        mesh.unbind();
        shaderProgram.unbind();
    }

    public void endScene() {
        mainFrameBuffer.unbind();
    }

    public void present() {
        glBindFramebuffer(GL_READ_FRAMEBUFFER, mainFrameBuffer.getHandle());
        glBindFramebuffer(GL_DRAW_FRAMEBUFFER, 0);
        glBlitFramebuffer(
                0, 0, mainFrameBuffer.getWidth(), mainFrameBuffer.getHeight(),
                0, 0, width, height,
                GL_COLOR_BUFFER_BIT,
                GL_NEAREST
        );

        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    public void clear() {
        glClear(GL_DEPTH_BUFFER_BIT | GL_COLOR_BUFFER_BIT);
    }

    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Width and height must be greater than zero!");
        }
        if (width == this.width && height == this.height) {
            return;
        }

        mainFrameBuffer.resize(width, height);
        pingFrameBuffer.resize(width, height);
        pongFrameBuffer.resize(width, height);

        this.width = width;
        this.height = height;
    }

    public void delete() {
        pongFrameBuffer.delete();
        pingFrameBuffer.delete();
        mainFrameBuffer.delete();
    }

    @Subscribe
    private void onEvent(WindowResizeEvent event) {
        Window window = event.getWindow();

        resize(window.getWidth(), window.getHeight());
    }

}