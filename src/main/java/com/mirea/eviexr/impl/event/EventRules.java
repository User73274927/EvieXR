package com.mirea.eviexr.impl.event;

import com.mirea.eviexr.api.InputFrame;
import com.mirea.eviexr.api.event.EventCondition;
import com.mirea.eviexr.api.event.EventDispatchException;
import com.mirea.eviexr.api.event.InputEvent;
import com.mirea.eviexr.api.event.Subscription;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/** Внутренний реестр правил и подписок. */
public final class EventRules {
    private final Map<String, Rule> rules = new LinkedHashMap<>();

    /** Создаёт пустой реестр. */
    public EventRules() {
    }

    /**
     * Добавляет активное правило.
     *
     * @param id уникальный идентификатор правила
     * @param condition условие возникновения события
     */
    public void register(String id, EventCondition condition) {
        Objects.requireNonNull(condition, "Нужно условие события");
        if (rules.putIfAbsent(id, new Rule(condition)) != null) {
            throw new IllegalArgumentException("Правило уже зарегистрировано: " + id);
        }
    }

    /**
     * Меняет активность правила.
     *
     * @param id идентификатор правила
     * @param active включить ли правило
     */
    public void setActive(String id, boolean active) {
        rule(id).active = active;
    }

    /**
     * Удаляет правило и его подписки.
     *
     * @param id идентификатор правила
     * @return было ли правило удалено
     */
    public boolean remove(String id) {
        Rule removed = rules.remove(id);
        if (removed == null) {
            return false;
        }
        removed.handlers.clear();
        return true;
    }

    /**
     * Добавляет обработчик к правилу.
     *
     * @param id идентификатор правила
     * @param handler обработчик события
     * @return подписка обработчика
     */
    public Subscription subscribe(String id, Consumer<InputEvent> handler) {
        Objects.requireNonNull(handler, "Нужен обработчик события");
        Rule rule = rule(id);
        var token = new Object();
        rule.handlers.put(token, handler);
        return () -> rule.handlers.remove(token);
    }

    /**
     * Проверяет активные условия и фиксирует состав рассылки для этого кадра.
     *
     * @param previousFrame последний опубликованный кадр
     * @param currentFrame новый кадр
     * @return действие для вызова обработчиков после публикации кадра
     */
    public Runnable prepareDispatch(InputFrame previousFrame, InputFrame currentFrame) {
        var deliveries = new ArrayList<Delivery>();
        rules.forEach((id, rule) -> {
            if (rule.active && rule.condition.matches(previousFrame, currentFrame)) {
                var event = new InputEvent(id, previousFrame, currentFrame);
                deliveries.add(new Delivery(event, List.copyOf(rule.handlers.values())));
            }
        });
        return () -> dispatch(deliveries);
    }

    private static void dispatch(List<Delivery> deliveries) {
        EventDispatchException failure = null;
        for (Delivery delivery : deliveries) {
            for (Consumer<InputEvent> handler : delivery.handlers()) {
                try {
                    handler.accept(delivery.event());
                } catch (RuntimeException exception) {
                    if (failure == null) {
                        failure = new EventDispatchException(exception);
                    } else {
                        failure.addSuppressed(exception);
                    }
                }
            }
        }
        if (failure != null) {
            throw failure;
        }
    }

    private Rule rule(String id) {
        Rule rule = rules.get(id);
        if (rule == null) {
            throw new IllegalArgumentException("Неизвестное правило: " + id);
        }
        return rule;
    }

    private static final class Rule {
        private final EventCondition condition;
        private final Map<Object, Consumer<InputEvent>> handlers = new LinkedHashMap<>();
        private boolean active = true;

        private Rule(EventCondition condition) {
            this.condition = condition;
        }
    }

    private record Delivery(InputEvent event, List<Consumer<InputEvent>> handlers) {
    }
}
