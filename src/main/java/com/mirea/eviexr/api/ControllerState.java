package com.mirea.eviexr.api;

import java.util.Optional;
import java.util.OptionalDouble;

/** Снимок общих элементов ввода контроллера. */
public interface ControllerState extends DeviceState {
    /**
     * Возвращает состояние кнопки выбора.
     *
     * @return true для нажатой кнопки, false для отпущенной или пустое значение
     *         при отсутствии данных
     */
    Optional<Boolean> selectPressed();

    /**
     * Возвращает значение аналогового курка.
     *
     * @return значение курка или пустое значение при отсутствии данных
     */
    OptionalDouble trigger();

    /**
     * Возвращает положение и состояние кнопки стика.
     *
     * @return состояние стика или пустое значение при отсутствии данных
     */
    Optional<Stick> stick();
}
