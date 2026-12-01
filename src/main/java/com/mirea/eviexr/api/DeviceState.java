package com.mirea.eviexr.api;

import java.util.Optional;

/** Неизменяемый снимок состояния устройства за один кадр. */
public interface DeviceState {
    /**
     * Возвращает положение и ориентацию устройства.
     *
     * @return поза или пустое значение, если отслеживание недоступно
     */
    Optional<Pose> pose();
}
