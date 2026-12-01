package com.mirea.eviexr.api.event;

import com.mirea.eviexr.api.DeviceRef;
import com.mirea.eviexr.api.DeviceState;
import com.mirea.eviexr.api.Stick;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.BiPredicate;
import java.util.function.Function;

/** Готовые условия переходов. Для сравнения данные должны быть доступны в обоих кадрах. */
public final class Conditions {
    private Conditions() {
    }

    /**
     * Проверяет переход кнопки из отпущенного состояния в нажатое.
     *
     * @param <D> тип состояния модели
     * @param device ссылка на устройство
     * @param getter функция чтения состояния кнопки
     * @return условие нажатия
     */
    public static <D extends DeviceState> EventCondition buttonPressed(
            DeviceRef<D> device, Function<? super D, Optional<Boolean>> getter) {
        return transition(device, getter, (before, after) -> !before && after);
    }

    /**
     * Проверяет переход кнопки из нажатого состояния в отпущенное.
     *
     * @param <D> тип состояния модели
     * @param device ссылка на устройство
     * @param getter функция чтения состояния кнопки
     * @return условие отпускания
     */
    public static <D extends DeviceState> EventCondition buttonReleased(
            DeviceRef<D> device, Function<? super D, Optional<Boolean>> getter) {
        return transition(device, getter, (before, after) -> before && !after);
    }

    /**
     * Проверяет, что расстояние между положениями стика достигло заданного порога.
     *
     * @param <D> тип состояния модели
     * @param device ссылка на устройство
     * @param getter функция чтения стика
     * @param minDistance положительный порог в единицах положения стика
     * @return условие движения стика
     * @throws IllegalArgumentException если порог неконечный или неположительный
     */
    public static <D extends DeviceState> EventCondition stickMoved(
            DeviceRef<D> device, Function<? super D, Optional<Stick>> getter, double minDistance) {
        if (!Double.isFinite(minDistance) || minDistance <= 0) {
            throw new IllegalArgumentException("Расстояние должно быть конечным и положительным");
        }
        return transition(device, getter, (before, after) ->
                after.position().subtract(before.position()).length() >= minDistance);
    }

    /**
     * Проверяет переход значения оси снизу к порогу или выше.
     *
     * @param <D> тип состояния модели
     * @param device ссылка на устройство
     * @param getter функция чтения значения оси
     * @param threshold конечный порог в единицах значения оси
     * @return условие пересечения порога
     * @throws IllegalArgumentException если порог неконечный
     */
    public static <D extends DeviceState> EventCondition axisCrossedAbove(
            DeviceRef<D> device, Function<? super D, OptionalDouble> getter, double threshold) {
        Objects.requireNonNull(getter, "Нужна функция чтения оси");
        if (!Double.isFinite(threshold)) {
            throw new IllegalArgumentException("Порог оси должен быть конечным");
        }
        return transition(device, state -> {
            OptionalDouble value = getter.apply(state);
            return value.isPresent() ? Optional.of(value.getAsDouble()) : Optional.<Double>empty();
        }, (before, after) -> before < threshold && after >= threshold);
    }

    private static <D extends DeviceState, T> EventCondition transition(
            DeviceRef<D> device, Function<? super D, Optional<T>> getter, BiPredicate<T, T> matches) {
        Objects.requireNonNull(device, "Нужна ссылка на устройство");
        Objects.requireNonNull(getter, "Нужна функция чтения состояния");
        return (previousFrame, currentFrame) -> {
            var before = previousFrame.device(device).flatMap(getter);
            return before.isPresent() && currentFrame.device(device).flatMap(getter)
                    .filter(after -> matches.test(before.orElseThrow(), after)).isPresent();
        };
    }
}
