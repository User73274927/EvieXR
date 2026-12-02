package com.mirea.eviexr;

import com.mirea.eviexr.api.ControllerState;
import com.mirea.eviexr.api.EvieXR;
import com.mirea.eviexr.api.InputAdapter;
import com.mirea.eviexr.api.Pose;
import com.mirea.eviexr.api.Stick;
import com.mirea.eviexr.api.event.Conditions;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/** Показывает, как подключить контроллер и подписаться на событие ввода. */
public final class Main {
    private Main() {
    }

    /**
     * Имитирует нажатие, удержание и отпускание кнопки выбора.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        var samples = List.of(false, true, true, false).iterator();
        var adapter = new InputAdapter();
        adapter.registerContract(DemoController.class, id ->
                Optional.of(new DemoController(Optional.of(samples.next()))));

        var evie = new EvieXR();
        evie.registerAdapter("sim", adapter);
        var right = evie.connectDevice("sim", "right", DemoController.class);
        evie.registerRule("confirm", Conditions.buttonPressed(right, ControllerState::selectPressed));

        try (var subscription = evie.subscribe("confirm", event ->
                System.out.println("Выбор подтверждён в кадре " + event.currentFrame().number()))) {
            while (samples.hasNext()) {
                evie.update();
            }
        }
    }

    private record DemoController(Optional<Boolean> selectPressed) implements ControllerState {
        @Override
        public Optional<Pose> pose() {
            return Optional.empty();
        }

        @Override
        public OptionalDouble trigger() {
            return OptionalDouble.empty();
        }

        @Override
        public Optional<Stick> stick() {
            return Optional.empty();
        }
    }
}
