package com.mirea.eviexr.api.event;

import com.mirea.eviexr.api.InputFrame;

/** Условие возникновения события, вычисляемое по двум соседним кадрам. */
@FunctionalInterface
public interface EventCondition {
    /**
     * Проверяет, произошло ли событие.
     *
     * @param previousFrame последний опубликованный кадр
     * @param currentFrame новый кадр ввода
     * @return true, если правило сработало
     */
    boolean matches(InputFrame previousFrame, InputFrame currentFrame);
}
