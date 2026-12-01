package com.mirea.eviexr.api;

import java.util.Optional;

/**
 * Контракт чтения экземпляров одной модели. Во время одного обновления
 * все контракты адаптера читают данные из одного подготовленного снимка движка.
 *
 * @param <D> тип состояния модели
 */
public interface InputContract<D extends DeviceState> {
    /**
     * Возвращает состояние устройства из подготовленного снимка.
     *
     * @param localId идентификатор устройства внутри адаптера
     * @return неизменяемое состояние или пустое значение, если устройство недоступно
     */
    Optional<D> getState(String localId);
}
