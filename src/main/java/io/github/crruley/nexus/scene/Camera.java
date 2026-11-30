package io.github.crruley.nexus.scene;

public class Camera {

    private float fieldOfView;
    private float nearPlane;
    private float farPlane;
    private Transform transform;

    public Camera(float fieldOfView, float nearPlane, float farPlane, Transform transform) {
        this.fieldOfView = fieldOfView;
        this.nearPlane = nearPlane;
        this.farPlane = farPlane;
        this.transform = transform;
    }

    public float getFieldOfView() {
        return fieldOfView;
    }

    public float getNearPlane() {
        return nearPlane;
    }

    public float getFarPlane() {
        return farPlane;
    }

    public Transform getTransform() {
        return transform;
    }

    public void setFieldOfView(float fieldOfView) {
        this.fieldOfView = fieldOfView;
    }

    public void setNearPlane(float nearPlane) {
        this.nearPlane = nearPlane;
    }

    public void setFarPlane(float farPlane) {
        this.farPlane = farPlane;
    }

    public void setTransform(Transform transform) {
        this.transform = transform;
    }

    public void update() {
        transform.snapshot();
    }

}