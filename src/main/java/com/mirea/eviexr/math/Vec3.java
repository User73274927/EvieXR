package com.mirea.eviexr.math;

/** Изменяемый трёхмерный вектор. Операции возвращают новые векторы. */
public final class Vec3 {
    /** Координата по оси X. */
    public double x;

    /** Координата по оси Y. */
    public double y;

    /** Координата по оси Z. */
    public double z;

    /**
     * Создаёт вектор по координатам.
     *
     * @param x координата по оси X
     * @param y координата по оси Y
     * @param z координата по оси Z
     */
    public Vec3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /**
     * Переносит двумерный вектор в плоскость XY.
     *
     * @param vector двумерный вектор
     */
    public Vec3(Vec2 vector) {
        this(vector.x, vector.y, 0);
    }

    /**
     * Создаёт отдельный нулевой вектор.
     *
     * @return вектор с нулевыми координатами
     */
    public static Vec3 zero() {
        return new Vec3(0, 0, 0);
    }

    /** Возвращает координату по оси X.
     *
     * @return значение координаты x
     */
    public double x() {
        return x;
    }

    /** Возвращает координату по оси Y.
     *
     * @return значение координаты y
     */
    public double y() {
        return y;
    }

    /** Возвращает координату по оси Z.
     *
     * @return значение координаты z
     */
    public double z() {
        return z;
    }

    /**
     * Складывает два вектора покоординатно.
     *
     * @param other второе слагаемое
     * @return сумма векторов
     */
    public Vec3 add(Vec3 other) {
        return new Vec3(x + other.x, y + other.y, z + other.z);
    }

    /**
     * Вычитает другой вектор из текущего.
     *
     * @param other вычитаемый вектор
     * @return разность векторов
     */
    public Vec3 subtract(Vec3 other) {
        return new Vec3(x - other.x, y - other.y, z - other.z);
    }

    /**
     * Умножает координаты на число.
     *
     * @param factor множитель
     * @return масштабированный вектор
     */
    public Vec3 scale(double factor) {
        return new Vec3(x * factor, y * factor, z * factor);
    }

    /**
     * Вычисляет скалярное произведение.
     *
     * @param other второй вектор
     * @return скалярное произведение
     */
    public double dot(Vec3 other) {
        return x * other.x + y * other.y + z * other.z;
    }

    /**
     * Вычисляет векторное произведение текущего и заданного векторов.
     *
     * @param other второй вектор
     * @return векторное произведение по правилу правой руки
     */
    public Vec3 cross(Vec3 other) {
        return new Vec3(y * other.z - z * other.y, z * other.x - x * other.z,
                x * other.y - y * other.x);
    }

    /**
     * Вычисляет евклидову длину вектора.
     *
     * @return длина вектора
     */
    public double length() {
        return Math.hypot(Math.hypot(x, y), z);
    }

    /**
     * Приводит вектор к единичной длине.
     *
     * @return единичный вектор того же направления
     * @throws IllegalStateException если вектор нулевой или содержит неконечную координату
     */
    public Vec3 normalized() {
        double largest = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));
        if (largest == 0 || !Double.isFinite(largest)) {
            throw new IllegalStateException("Для нормализации нужен ненулевой вектор с конечными координатами");
        }
        // Приводим координаты к диапазону от −1 до 1 перед вычислением длины.
        var scaled = new Vec3(x / largest, y / largest, z / largest);
        return scaled.scale(1 / scaled.length());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Vec3 vector
                && Double.compare(x, vector.x) == 0
                && Double.compare(y, vector.y) == 0
                && Double.compare(z, vector.z) == 0;
    }

    @Override
    public int hashCode() {
        int hash = Double.hashCode(x);
        hash = 31 * hash + Double.hashCode(y);
        hash = 31 * hash + Double.hashCode(z);
        return hash;
    }

    @Override
    public String toString() {
        return "Vec3[x=" + x + ", y=" + y + ", z=" + z + "]";
    }
}
