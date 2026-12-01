package com.mirea.eviexr.api;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Собирает кадры ввода. Приложение использует экземпляр из одного потока. */
public final class EvieXR {
    private final Map<String, InputAdapter> adapters = new LinkedHashMap<>();
    private final Map<DeviceKey, ConnectedDevice<?>> devices = new LinkedHashMap<>();
    private InputFrame currentFrame = new InputFrame(0, Map.of());
    private boolean updating;

    /** Создаёт экземпляр с пустым начальным кадром. */
    public EvieXR() {
    }

    /**
     * Регистрирует адаптер ввода.
     *
     * @param id уникальный идентификатор адаптера
     * @param adapter адаптер ввода
     * @throws IllegalArgumentException если идентификатор пуст или уже занят
     * @throws IllegalStateException если идёт обновление кадра
     */
    public void registerAdapter(String id, InputAdapter adapter) {
        requireIdle();
        requireId(id);
        Objects.requireNonNull(adapter, "Нужен адаптер ввода");
        if (adapters.putIfAbsent(id, adapter) != null) {
            throw new IllegalArgumentException("Адаптер уже зарегистрирован: " + id);
        }
    }

    /**
     * Подключает экземпляр устройства и связывает его с контрактом модели.
     *
     * @param <D> тип состояния модели
     * @param adapterId идентификатор зарегистрированного адаптера
     * @param localId идентификатор экземпляра внутри адаптера
     * @param model точный класс состояния модели
     * @return ссылка для чтения состояния устройства из кадра
     * @throws IllegalArgumentException если идентификатор пуст, адаптер неизвестен
     *                                  или устройство уже подключено
     * @throws IllegalStateException если контракт отсутствует или идёт обновление кадра
     */
    public <D extends DeviceState> DeviceRef<D> connectDevice(String adapterId, String localId, Class<D> model) {
        requireIdle();
        requireId(adapterId);
        requireId(localId);
        Objects.requireNonNull(model, "Нужен класс состояния модели");
        InputAdapter adapter = adapters.get(adapterId);
        if (adapter == null) {
            throw new IllegalArgumentException("Неизвестный адаптер: " + adapterId);
        }

        var key = new DeviceKey(adapterId, localId);
        if (devices.containsKey(key)) {
            throw new IllegalArgumentException("Устройство уже подключено: " + adapterId + "/" + localId);
        }
        var ref = new DeviceRef<>(adapterId, localId, model);
        devices.put(key, new ConnectedDevice<>(ref, adapter.contractFor(adapterId, model)));
        return ref;
    }

    /**
     * Читает подключённые устройства по одному разу в порядке подключения.
     * Если контракт выбрасывает исключение, оно передаётся вызывающему коду,
     * а содержимое и номер текущего кадра сохраняются.
     *
     * @throws IllegalStateException если обновление уже выполняется
     */
    public void update() {
        requireIdle();
        updating = true;
        try {
            var states = new LinkedHashMap<DeviceRef<?>, DeviceState>();
            for (var device : devices.values()) {
                var ref = device.ref();
                device.contract().getState(ref.localId()).ifPresent(state -> states.put(ref, state));
            }
            currentFrame = new InputFrame(currentFrame.number() + 1, states);
        } finally {
            updating = false;
        }
    }

    /**
     * Возвращает состояние ввода, доступное приложению.
     *
     * @return последний успешно опубликованный кадр
     */
    public InputFrame currentFrame() {
        return currentFrame;
    }

    private void requireIdle() {
        if (updating) {
            throw new IllegalStateException("Идёт обновление кадра ввода");
        }
    }

    private static void requireId(String id) {
        if (Objects.requireNonNull(id, "Нужен идентификатор").isBlank()) {
            throw new IllegalArgumentException("Идентификатор должен быть непустым");
        }
    }

    private record DeviceKey(String adapterId, String localId) {
    }

    private record ConnectedDevice<D extends DeviceState>(DeviceRef<D> ref, InputContract<D> contract) {
    }
}
