# EvieXR

EvieXR — Java-библиотека для обработки ввода и событий в приложениях дополненной и виртуальной реальности. Первый этап реализует подключение устройств и чтение кадров ввода через контракты моделей.

## Сценарий выбора объекта

Пользователь наводится на виртуальный объект и нажимает кнопку выбора на контроллере. Приложение определяет, на какой объект он навёлся. EvieXR предоставляет состояние кнопки в каждом кадре. На следующем этапе правило события будет вызывать обработчик один раз при переходе от отпущенной кнопки к нажатой.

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

## Проверка

С JDK 17 можно выполнить сборку, тесты и генерацию Javadoc:

```sh
./gradlew build javadoc
```
