package com.mirea.eviexr.api;

import com.mirea.eviexr.api.event.EventCondition;
import com.mirea.eviexr.api.event.EventDispatchException;
import com.mirea.eviexr.api.event.InputEvent;
import com.mirea.eviexr.api.event.Subscription;
import com.mirea.eviexr.impl.event.EventRules;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/** Собирает кадры ввода и обрабатывает события. Приложение использует экземпляр из одного потока. */
public final class EvieXR {
    private final Map<String, InputAdapter> adapters = new LinkedHashMap<>();
    private final Map<DeviceKey, ConnectedDevice<?>> devices = new LinkedHashMap<>();
    private final EventRules eventRules = new EventRules();
    private InputFrame currentFrame = new InputFrame(0, Map.of());
    private boolean updating;
    private boolean dispatching;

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
     * Регистрирует активное правило возникновения события.
     * Изменения правил из обработчиков применяются к следующему кадру.
     *
     * @param ruleId уникальный непустой идентификатор правила
     * @param condition условие события
     * @throws IllegalArgumentException если идентификатор пуст или уже занят
     * @throws IllegalStateException если идёт опрос устройств или проверка условий
     */
    public void registerRule(String ruleId, EventCondition condition) {
        requireRuleConfiguration();
        requireId(ruleId);
        eventRules.register(ruleId, condition);
    }

    /**
     * Включает или отключает правило, сохраняя его подписки.
     *
     * @param ruleId идентификатор правила
     * @param active включить ли правило
     * @throws IllegalArgumentException если правило неизвестно
     * @throws IllegalStateException если идёт опрос устройств или проверка условий
     */
    public void setRuleActive(String ruleId, boolean active) {
        requireRuleConfiguration();
        eventRules.setActive(ruleId, active);
    }

    /**
     * Удаляет правило вместе с его подписками.
     *
     * @param ruleId идентификатор правила
     * @return было ли правило удалено
     * @throws IllegalStateException если идёт опрос устройств или проверка условий
     */
    public boolean removeRule(String ruleId) {
        requireRuleConfiguration();
        return eventRules.remove(ruleId);
    }

    /**
     * Подписывает обработчик на правило. Подписка из обработчика действует со следующего кадра.
     *
     * @param ruleId идентификатор правила
     * @param handler обработчик события
     * @return подписка, которую можно отменить вызовом close()
     * @throws IllegalArgumentException если правило неизвестно
     * @throws IllegalStateException если идёт опрос устройств или проверка условий
     */
    public Subscription subscribe(String ruleId, Consumer<InputEvent> handler) {
        requireRuleConfiguration();
        Subscription subscription = eventRules.subscribe(ruleId, handler);
        return () -> {
            requireRuleConfiguration();
            subscription.close();
        };
    }

    /**
     * Читает устройства в порядке подключения, проверяет условия и публикует кадр.
     * Затем вызывает обработчики в порядке регистрации правил и подписок.
     * При ошибке чтения или проверки условия текущий кадр сохраняется.
     *
     * @throws IllegalStateException если обновление уже выполняется
     * @throws EventDispatchException если обработчик выбросил RuntimeException.
     *         Остальные обработчики вызываются, кадр остаётся опубликованным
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
            var nextFrame = new InputFrame(currentFrame.number() + 1, states);
            Runnable dispatch = eventRules.prepareDispatch(currentFrame, nextFrame);
            currentFrame = nextFrame;
            dispatching = true;
            dispatch.run();
        } finally {
            dispatching = false;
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

    private void requireRuleConfiguration() {
        if (!dispatching) {
            requireIdle();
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
