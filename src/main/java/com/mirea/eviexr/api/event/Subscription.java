package com.mirea.eviexr.api.event;

/** Подписка одного обработчика на правило. */
@FunctionalInterface
public interface Subscription extends AutoCloseable {
    /**
     * Отменяет подписку. Повторный вызов оставляет её отменённой.
     * Вызов из обработчика вступает в силу со следующего кадра.
     *
     * @throws IllegalStateException если вызвано во время опроса устройств или проверки условий
     */
    @Override
    void close();
}
