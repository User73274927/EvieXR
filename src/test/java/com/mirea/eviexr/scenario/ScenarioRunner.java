package com.mirea.eviexr.scenario;

import com.mirea.eviexr.api.ControllerState;
import com.mirea.eviexr.api.EvieXR;
import com.mirea.eviexr.api.HeadsetState;
import com.mirea.eviexr.api.InputAdapter;
import com.mirea.eviexr.api.Pose;
import com.mirea.eviexr.api.Stick;
import com.mirea.eviexr.api.event.Conditions;
import com.mirea.eviexr.math.Vec2;
import com.mirea.eviexr.math.Vec3;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Scanner;
import java.util.function.Consumer;
import java.util.function.Function;

/** Запускает заранее подготовленный текстовый сценарий EvieXR. */
public final class ScenarioRunner {
    private static final String ADAPTER_ID = "sim";
    private static final String HEADSET_ID = "head";
    private static final String CONTROLLER_ID = "right";

    private ScenarioRunner() {
    }

    /**
     * Читает сценарий из стандартного ввода и печатает результат после каждого кадра.
     *
     * @param args аргументы командной строки
     * @throws IOException при ошибке чтения
     */
    public static void main(String[] args) throws IOException {
        var reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        var parser = new Parser(reader);
        var playback = new Playback();
        long time = 0;
        for (Frame frame; (frame = parser.readFrame()) != null; ) {
            time += frame.dt();
            for (var action : frame.actions()) {
                action.accept(playback);
            }
            playback.evie.update();
            String calls = playback.calls.isEmpty() ? "NONE" : String.join(", ", playback.calls);
            System.out.println(playback.evie.currentFrame().number() + " " + time + " " + calls);
            playback.calls.clear();
        }
    }

    private record Frame(int dt, List<Consumer<Playback>> actions) {
    }

    private record HeadsetData(Optional<Pose> pose) implements HeadsetState {
    }

    private record Controller(Optional<Pose> pose, Optional<Boolean> selectPressed,
                              OptionalDouble trigger, Optional<Stick> stick) implements ControllerState {
    }

    private static final class Playback {
        private final EvieXR evie = new EvieXR();
        private final List<String> calls = new ArrayList<>();
        private HeadsetData headset;
        private Controller controller;

        private Playback() {
            headset = new HeadsetData(Optional.of(new Pose(new Vec3(0, 1.60, 0), Vec3.zero())));
            controller = new Controller(
                    Optional.of(new Pose(new Vec3(0.25, 1.25, -0.35), new Vec3(0, 30, 0))),
                    Optional.of(false), OptionalDouble.of(0),
                    Optional.of(new Stick(new Vec2(0, 0), false)));

            var adapter = new InputAdapter();
            adapter.registerContract(HeadsetData.class, id -> Optional.of(headset));
            adapter.registerContract(Controller.class, id -> Optional.of(controller));
            evie.registerAdapter(ADAPTER_ID, adapter);
            evie.connectDevice(ADAPTER_ID, HEADSET_ID, HeadsetData.class);
            var controllerRef = evie.connectDevice(ADAPTER_ID, CONTROLLER_ID, Controller.class);

            evie.registerRule("choose", Conditions.buttonPressed(controllerRef, ControllerState::selectPressed));
            evie.registerRule("release", Conditions.buttonReleased(controllerRef, ControllerState::selectPressed));
            evie.registerRule("move", Conditions.stickMoved(controllerRef, ControllerState::stick, 0.5));
            evie.registerRule("trigger", Conditions.axisCrossedAbove(controllerRef, ControllerState::trigger, 0.7));
            subscribe("listener", "choose");
            subscribe("released", "release");
            subscribe("moved", "move");
            subscribe("threshold", "trigger");

            // Начальный снимок для сравнения с первым кадром сценария.
            evie.update();
        }

        private void pose(String id, Pose pose) {
            if (id.equals(HEADSET_ID)) {
                headset = new HeadsetData(Optional.of(pose));
            } else {
                controller = new Controller(Optional.of(pose), controller.selectPressed(),
                        controller.trigger(), controller.stick());
            }
        }

        private void button(boolean pressed) {
            controller = new Controller(controller.pose(), Optional.of(pressed),
                    controller.trigger(), controller.stick());
        }

        private void axis(double value) {
            controller = new Controller(controller.pose(), controller.selectPressed(),
                    OptionalDouble.of(value), controller.stick());
        }

        private void stick(Vec2 position, Optional<Boolean> pressed) {
            boolean button = pressed.orElseGet(() -> controller.stick().orElseThrow().pressed());
            controller = new Controller(controller.pose(), controller.selectPressed(), controller.trigger(),
                    Optional.of(new Stick(position, button)));
        }

        private void subscribe(String id, String rule) {
            evie.subscribe(rule, event -> calls.add(id + " " + event.ruleId()));
        }
    }

    private static final class Parser {
        private final BufferedReader reader;
        private int number;

        private Parser(BufferedReader reader) {
            this.reader = reader;
        }

        private Frame readFrame() throws IOException {
            String header;
            do {
                header = reader.readLine();
                if (header == null) {
                    return null;
                }
                number++;
            } while (header.isBlank());

            try {
                int[] values = parseLine(header, line -> new int[]{count(line), count(line)});
                var actions = new ArrayList<Consumer<Playback>>();
                for (int i = 0; i < values[0]; i++) {
                    number++;
                    actions.add(parseLine(reader.readLine(), this::action));
                }
                return new Frame(values[1], actions);
            } catch (RuntimeException exception) {
                throw new IllegalArgumentException("stdin:" + number + ": " + exception.getMessage(), exception);
            }
        }

        private Consumer<Playback> action(Scanner line) {
            String command = line.next();
            return switch (command) {
                case "BUTTON" -> {
                    control(line, "select");
                    boolean pressed = flag(line);
                    yield playback -> playback.button(pressed);
                }
                case "AXIS" -> {
                    control(line, "trigger");
                    double value = number(line);
                    yield playback -> playback.axis(value);
                }
                case "STICK" -> {
                    control(line, "stick");
                    Vec2 position = vector2(line);
                    Optional<Boolean> pressed = line.hasNext() ? Optional.of(flag(line)) : Optional.empty();
                    yield playback -> playback.stick(position, pressed);
                }
                case "POSE" -> {
                    String id = line.next();
                    expect(id.equals(HEADSET_ID) || id.equals(CONTROLLER_ID), "Неизвестное устройство: " + id);
                    Pose pose = pose(line);
                    yield playback -> playback.pose(id, pose);
                }
                default -> throw new IllegalArgumentException("Неизвестная команда: " + command);
            };
        }

        private void control(Scanner line, String expected) {
            String id = line.next();
            expect(id.equals(CONTROLLER_ID), "Ожидался идентификатор контроллера " + CONTROLLER_ID);
            expect(line.next().equals(expected), "Ожидался элемент управления " + expected);
        }

        private static <T> T parseLine(String text, Function<Scanner, T> read) {
            expect(text != null && !text.isBlank(), "Ожидалась непустая строка");
            try (var line = new Scanner(text).useLocale(Locale.ROOT)) {
                T value = read.apply(line);
                if (line.hasNext()) {
                    throw new IllegalArgumentException("Лишний аргумент: " + line.next());
                }
                return value;
            } catch (NoSuchElementException exception) {
                throw new IllegalArgumentException("Не хватает аргументов", exception);
            }
        }

        private static Pose pose(Scanner line) {
            return new Pose(vector3(line), vector3(line));
        }

        private static Vec3 vector3(Scanner line) {
            return new Vec3(number(line), number(line), number(line));
        }

        private static Vec2 vector2(Scanner line) {
            return new Vec2(number(line), number(line));
        }

        private static double number(Scanner line) {
            double value = Double.parseDouble(line.next());
            expect(Double.isFinite(value), "Координата или числовой параметр должны быть конечными");
            return value;
        }

        private static int count(Scanner line) {
            int value = Integer.parseInt(line.next());
            expect(value >= 0, "Ожидалось неотрицательное целое число");
            return value;
        }

        private static boolean flag(Scanner line) {
            String value = line.next();
            expect(value.equals("0") || value.equals("1"), "Ожидалось 0 или 1");
            return value.equals("1");
        }

        private static void expect(boolean condition, String message) {
            if (!condition) {
                throw new IllegalArgumentException(message);
            }
        }
    }
}
