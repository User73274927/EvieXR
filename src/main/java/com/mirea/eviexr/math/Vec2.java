package com.mirea.eviexr.math;

/** Изменяемый двумерный вектор. Операции возвращают новые векторы. */
public final class Vec2 {
    /** Координата по оси X. */
    public double x;

    /** Координата по оси Y. */
    public double y;

    /**
     * Создаёт вектор по координатам.
     *
     * @param x координата по оси X
     * @param y координата по оси Y
     */
    public Vec2(double x, double y) {
        this.x = x;
        this.y = y;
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

    /**
     * Складывает два вектора покоординатно.
     *
     * @param other второе слагаемое
     * @return сумма векторов
     */
    public Vec2 add(Vec2 other) {
        return new Vec2(x + other.x, y + other.y);
    }

    /**
     * Вычитает другой вектор из текущего.
     *
     * @param other вычитаемый вектор
     * @return разность векторов
     */
    public Vec2 subtract(Vec2 other) {
        return new Vec2(x - other.x, y - other.y);
    }

    /**
     * Умножает координаты на число.
     *
     * @param factor множитель
     * @return масштабированный вектор
     */
    public Vec2 scale(double factor) {
        return new Vec2(x * factor, y * factor);
    }

    /**
     * Вычисляет скалярное произведение.
     *
     * @param other второй вектор
     * @return скалярное произведение
     */
    public double dot(Vec2 other) {
        return x * other.x + y * other.y;
    }

    /**
     * Вычисляет евклидову длину вектора.
     *
     * @return длина вектора
     */
    public double length() {
        return Math.hypot(x, y);
    }

    /**
     * Приводит вектор к единичной длине.
     *
     * @return единичный вектор того же направления
     * @throws IllegalStateException если вектор нулевой или содержит неконечную координату
     */
    public Vec2 normalized() {
        double largest = Math.max(Math.abs(x), Math.abs(y));
        if (largest == 0 || !Double.isFinite(largest)) {
            throw new IllegalStateException("Для нормализации нужен ненулевой вектор с конечными координатами");
        }
        // Приводим координаты к диапазону от −1 до 1 перед вычислением длины.
        var scaled = new Vec2(x / largest, y / largest);
        return scaled.scale(1 / scaled.length());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Vec2 vector
                && Double.compare(x, vector.x) == 0
                && Double.compare(y, vector.y) == 0;
    }

    @Override
    public int hashCode() {
        int hash = Double.hashCode(x);
        hash = 31 * hash + Double.hashCode(y);
        return hash;
    }

    @Override
    public String toString() {
        return "Vec2[x=" + x + ", y=" + y + "]";
    }
}
