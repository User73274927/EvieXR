package com.mirea.eviexr.api;

import com.mirea.eviexr.math.Vec3;

/**
 * Положение в метрах и ориентация в градусах. Ось X направлена вправо, Y вверх,
 * направление вперёд совпадает с отрицательным направлением оси Z.
 * Повороты применяются вокруг фиксированных осей по правилу правой руки
 * в порядке yaw, pitch, roll. Компоненты вектора углов соответствуют осям X, Y и Z
 * (pitch, yaw и roll соответственно).
 *
 * @param position вектор положения в метрах
 * @param eulerAngles углы Эйлера в градусах по осям X, Y и Z
 */
public record Pose(Vec3 position, Vec3 eulerAngles) {
    /**
     * Создаёт позу из положения и углов Эйлера.
     *
     * @param position положение в метрах
     * @param eulerAngles углы Эйлера в градусах по осям X, Y и Z
     * @throws NullPointerException если положение или углы не заданы
     */
    public Pose {
        position = new Vec3(position.x, position.y, position.z);
        eulerAngles = new Vec3(eulerAngles.x, eulerAngles.y, eulerAngles.z);
    }

    /**
     * Возвращает копию вектора положения.
     *
     * @return независимая копия вектора
     */
    public Vec3 position() {
        return new Vec3(position.x, position.y, position.z);
    }

    /**
     * Возвращает копию вектора углов Эйлера.
     *
     * @return независимая копия вектора
     */
    public Vec3 eulerAngles() {
        return new Vec3(eulerAngles.x, eulerAngles.y, eulerAngles.z);
    }
}
