package com.mirea.eviexr.api;

/**
 * Типизированная ссылка на экземпляр устройства, подключённый к EvieXR.
 *
 * @param <D> тип состояния модели
 */
public final class DeviceRef<D extends DeviceState> {
    private final String adapterId;
    private final String localId;
    private final Class<D> model;

    DeviceRef(String adapterId, String localId, Class<D> model) {
        this.adapterId = adapterId;
        this.localId = localId;
        this.model = model;
    }

    /**
     * Возвращает идентификатор адаптера.
     *
     * @return имя адаптера в EvieXR
     */
    public String adapterId() {
        return adapterId;
    }

    /**
     * Возвращает локальный идентификатор.
     *
     * @return имя экземпляра устройства внутри адаптера
     */
    public String localId() {
        return localId;
    }

    /**
     * Возвращает тип, указанный при подключении устройства.
     *
     * @return класс состояния модели
     */
    public Class<D> model() {
        return model;
    }
}
