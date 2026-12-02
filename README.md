# EvieXR

EvieXR — Java-библиотека для обработки ввода и событий в приложениях дополненной и виртуальной реальности. Библиотека подключает устройства через контракты моделей, собирает кадры ввода и вызывает обработчики событий.

## Сценарий выбора объекта

Пользователь наводится на виртуальный объект и нажимает кнопку выбора на контроллере. Приложение определяет, на какой объект он навёлся. EvieXR предоставляет состояние кнопки в каждом кадре. Правило события вызывает обработчик один раз при переходе от отпущенной кнопки к нажатой.

### Как прочитать состояние

Публичные типы находятся в пакете `com.mirea.eviexr.api`. Пакет `com.mirea.eviexr.impl` содержит детали реализации.

В примере `ApplicationController` — состояние модели, которое интеграция приложения реализует как `ControllerState`. Метод `readController` той же интеграции возвращает `Optional<ApplicationController>` для запрошенного устройства.

```java
var adapter = new InputAdapter();
adapter.registerContract(ApplicationController.class, engineInput::readController);

var evie = new EvieXR();
evie.registerAdapter("xr", adapter);
var right = evie.connectDevice("xr", "right", ApplicationController.class);

// Выполняется в цикле приложения после подготовки снимка движка.
evie.update();

evie.currentFrame().device(right)
        .flatMap(ControllerState::selectPressed)
        .ifPresent(pressed -> System.out.println("Кнопка выбора нажата: " + pressed));
```

Во время одного вызова `update()` все контракты адаптера читают один подготовленный снимок движка. Пустой результат `getState()` означает, что устройство недоступно. Если устройство доступно, но его поза потеряна, пустое значение возвращает `pose()`.

### Как подписаться на событие

Публичные условия и типы событий находятся в пакете `com.mirea.eviexr.api.event`.

```java
import com.mirea.eviexr.api.event.Conditions;
```

После подключения контроллера зарегистрируйте правило и подпишитесь на него:

```java
evie.registerRule("confirm",
        Conditions.buttonPressed(right, ControllerState::selectPressed));

try (var subscription = evie.subscribe("confirm", event -> scene.confirmSelection())) {
    while (app.isRunning()) {
        // Контракты должны видеть подготовленный снимок движка для этого кадра.
        evie.update();
        app.render();
    }
}
```

Кроме `buttonPressed`, доступны `buttonReleased`, `stickMoved` и `axisCrossedAbove`.
Готовые условия сравнивают два соседних кадра, в каждом из которых есть данные об элементе
управления. Собственное условие можно передать как `(previousFrame, currentFrame) -> ...`.

## Проверка

С JDK 17 можно выполнить сборку, тесты и генерацию Javadoc:

```sh
./gradlew build javadoc
```

Пример в `Main.java` имитирует ввод контроллера и печатает подтверждение выбора
один раз. После сборки его можно запустить так:

```sh
java -cp build/classes/java/main com.mirea.eviexr.Main
```

Консольный сценарий читает команды пользователя из стандартного ввода и
печатает события после каждого кадра. Пример запуска на macOS и Linux:

```sh
./gradlew testClasses
java -cp build/classes/java/main:build/classes/java/test \
  com.mirea.eviexr.scenario.ScenarioRunner < src/test/resources/test/buttons-input.txt
```

Дополнительные входные файлы в `src/test/resources/test/` покрывают удержание
кнопки, пороги стика и курка, позы, пустые кадры и несколько действий в кадре.

Для каждого сценария рядом с файлом `*-input.txt` лежит ожидаемый вывод `*-output.txt`.
