package com.mirea.eviexr.api.event;

/** Ошибка одного или нескольких обработчиков после завершения рассылки в текущем кадре. */
public final class EventDispatchException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт ошибку рассылки с первой причиной.
     *
     * @param cause исключение первого обработчика с ошибкой
     */
    public EventDispatchException(RuntimeException cause) {
        super("Ошибка обработчика событий EvieXR", cause);
    }
}
