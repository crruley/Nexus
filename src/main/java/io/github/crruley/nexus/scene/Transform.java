package io.github.crruley.nexus.scene;

import io.github.crruley.nexus.math.Matrix4;
import io.github.crruley.nexus.math.Vector3;

public class Transform {

    private Vector3 position;
    private Vector3 rotation;
    private Vector3 scale;
    private final Vector3 previousPosition;
    private final Vector3 previousRotation;
    private final Vector3 previousScale;
    private final Vector3 interpolatedPosition;
    private final Vector3 interpolatedRotation;
    private final Vector3 interpolatedScale;
    private final Matrix4 transformationMatrix;

    public Transform() {
        this(new Vector3(), new Vector3(), new Vector3(1.0F, 1.0F, 1.0F));
    }

    public Transform(Vector3 position, Vector3 rotation, Vector3 scale) {
        this.position = position;
        this.rotation = rotation;
        this.scale = scale;
        previousPosition = new Vector3();
        previousRotation = new Vector3();
        previousScale = new Vector3();
        interpolatedPosition = new Vector3();
        interpolatedRotation = new Vector3();
        interpolatedScale = new Vector3();
        transformationMatrix = new Matrix4();

        snapshot();
        interpolate(1.0F);
    }

    public Vector3 getPosition() {
        return position;
    }

    public Vector3 getRotation() {
        return rotation;
    }

    public Vector3 getScale() {
        return scale;
    }

    public Vector3 getPreviousPosition() {
        return previousPosition;
    }

    public Vector3 getPreviousRotation() {
        return previousRotation;
    }

    public Vector3 getPreviousScale() {
        return previousScale;
    }

    public Vector3 getInterpolatedPosition() {
        return interpolatedPosition;
    }

    public Vector3 getInterpolatedRotation() {
        return interpolatedRotation;
    }

    public Vector3 getInterpolatedScale() {
        return interpolatedScale;
    }

    public Matrix4 getTransformationMatrix() {
        return transformationMatrix;
    }

    public void setPosition(Vector3 position) {
        this.position = position;
    }

    public void setRotation(Vector3 rotation) {
        this.rotation = rotation;
    }

    public void setScale(Vector3 scale) {
        this.scale = scale;
    }

    public void setZero() {
        position.setZero();
        rotation.setZero();
        scale.x = 1.0F;
        scale.y = 1.0F;
        scale.z = 1.0F;

        snapshot();
        interpolate(1.0F);
    }

    public void snapshot() {
       previousPosition.setCopy(position);
       previousRotation.setCopy(rotation);
       previousScale.setCopy(scale);
    }

    public void interpolate(float interpolation) {
        Vector3.lerp(interpolation, previousPosition, position, interpolatedPosition);
        Vector3.lerp(interpolation, previousRotation, rotation, interpolatedRotation);
        Vector3.lerp(interpolation, previousScale, scale, interpolatedScale);
        transformationMatrix.setTransformation(interpolatedPosition, interpolatedRotation, interpolatedScale);
    }

}