package com.mirea.eviexr.api;

import com.mirea.eviexr.math.Vec2;

/**
 * Состояние стика контроллера.
 *
 * @param position отклонение стика по горизонтали и вертикали
 * @param pressed нажата ли кнопка стика
 */
public record Stick(Vec2 position, boolean pressed) {
    /**
     * Создаёт снимок положения и нажатия стика.
     *
     * @param position отклонение стика по горизонтали и вертикали
     * @param pressed нажата ли кнопка стика
     * @throws NullPointerException если положение не задано
     */
    public Stick {
        position = new Vec2(position.x, position.y);
    }

    /**
     * Возвращает копию вектора положения.
     *
     * @return независимая копия вектора
     */
    public Vec2 position() {
        return new Vec2(position.x, position.y);
    }
}
