package com.mirea.eviexr.api;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Неизменяемый снимок доступных устройств за один кадр ввода. */
public final class InputFrame {
    private final long number;
    private final Map<DeviceRef<?>, DeviceState> states;

    InputFrame(long number, Map<DeviceRef<?>, DeviceState> states) {
        this.number = number;
        this.states = Map.copyOf(states);
    }

    /**
     * Возвращает порядковый номер кадра.
     *
     * @return номер кадра или 0 до первого обновления
     */
    public long number() {
        return number;
    }

    /**
     * Возвращает состояние указанного устройства в этом кадре.
     *
     * @param <D> тип состояния модели
     * @param device ссылка, полученная при подключении
     * @return состояние устройства или пустое значение, если его нет в кадре
     */
    public <D extends DeviceState> Optional<D> device(DeviceRef<D> device) {
        Objects.requireNonNull(device, "Нужна ссылка на устройство");
        return Optional.ofNullable(device.model().cast(states.get(device)));
    }
}
