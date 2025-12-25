# UI Testing (Selenium + Appium)

Автоматизированные UI-тесты для:
- **веб-версии Wikipedia** (Selenium WebDriver + TestNG)
- **Android-приложения Wikipedia** (Appium + TestNG)

Проект выполнен в формате тестового Maven-проекта на Java с разделением по пакетам и использованием Page Object.

## Результаты
Пример прогона тестов:

![Результаты тестов](resultTests.png)

## Покрытие сценариев

### Веб (Wikipedia)
В проекте реализовано **4 стабильных сценария** (выполняются по умолчанию):
- (✅) Открытие главной страницы и проверка наличия поисковой строки
- (✅) Проверка наличия блока “From today's featured article”
- (✅) Открытие случайной статьи (Random article) и проверка, что заголовок не пустой
- (✅) Переход в раздел `Current events` и проверка заголовка


### Мобильные (Wikipedia Android)
В проекте реализовано **3 стабильных сценария** (выполняются по умолчанию) и **1 дополнительный** (сейчас отключён):
- (✅) Поиск `Selenium` и проверка релевантности результатов (по заголовкам или описаниям)
- (✅) Очистка поискового запроса и проверка, что результаты исчезают
- (✅) Открытие статьи `Software testing` и прокрутка до секции `See also` (проверка наличия секции)


## Технологии
- Java 11+
- Maven 3.8+
- TestNG
- Selenium WebDriver
- Appium Java Client
- WebDriverManager

## Структура проекта
- `src/test/java/com/uitesting/pages/web` — Page Object для веб-версии
- `src/test/java/com/uitesting/pages/mobile` — Page Object для Android
- `src/test/java/com/uitesting/tests/web` — веб-тесты (TestNG)
- `src/test/java/com/uitesting/tests/mobile` — мобильные тесты (TestNG)
- `src/test/resources/testng.xml` — suite (запускает пакет `com.uitesting.tests.*`)
- `pom.xml` — запуск через `maven-surefire-plugin` + фильтрация по группам

## Конфигурация (через system properties)

Все параметры можно переопределять без правок кода (через `-D...`).

### Веб
- `browser=chrome|firefox|edge` (по умолчанию `chrome`)
- `webBaseUrl=https://en.wikipedia.org` (по умолчанию так)

### Mobile (Appium)
- `appiumServerUrl=http://127.0.0.1:4723` (по умолчанию так; код также пробует `/wd/hub`)
- `deviceName=emulator-5554` (по умолчанию так)
- `platformVersion=...` (опционально)
- `udid=...` (опционально)
- `appPackage=org.wikipedia` (по умолчанию так)
- `appActivity=org.wikipedia.main.MainActivity` (по умолчанию так)
- `noReset=true|false` (по умолчанию `true`)

Важно: если приложение после прошлых запусков «залипает» на нетипичном экране — запустите с `-DnoReset=false`.

## Запуск тестов

### Запуск всех тестов
```bash
mvn test  "-DappiumServerUrl=http://127.0.0.1:4723" "-DdeviceName=emulator-5554" "-DappPackage=org.wikipedia.alpha" "-DappActivity=org.wikipedia.main.MainActivity"
```

### Запуск только веб-тестов
```bash
mvn test -Dgroups=web
```

Пример (Edge):
```bash
mvn test -Dgroups=web -Dbrowser=edge
```

### Запуск только мобильных тестов
```bash
mvn test -Dgroups=mobile \
  -DappiumServerUrl=http://127.0.0.1:4723 \
  -DdeviceName=emulator-5554
```

Если ваш Appium ожидает `/wd/hub`, можно указать явно:
```bash
mvn test -Dgroups=mobile \
  -DappiumServerUrl=http://127.0.0.1:4723/wd/hub \
  -DdeviceName=emulator-5554
```

## Подготовка окружения для Mobile (Windows + Emulator)

### 1) Android SDK и эмулятор
1. Установите **Android Studio**
2. Через **SDK Manager** установите:
    - Android SDK Platform (под вашу версию эмулятора)
    - Android SDK Platform-Tools
    - Android Emulator
3. Через **AVD Manager** создайте и запустите эмулятор
4. Проверьте подключение:
   ```bash
   adb devices
   ```

### 2) Appium 2 + UiAutomator2
1. Установите **Node.js LTS**
2. Установите Appium и драйвер:
   ```bash
   npm install -g appium
   appium driver install uiautomator2
   ```
3. Запустите сервер:
   ```bash
   appium --address 127.0.0.1 --port 4723
   ```

### 3) Установка Wikipedia на эмулятор
Рекомендуемый вариант — установить приложение из **Google Play** внутри эмулятора.

Также в репозитории лежит APK:
- `app-alpha-universal-release.apk`

Установка APK вручную:
```bash
adb install -r app-alpha-universal-release.apk
```


## Отчёты Maven/TestNG
Стандартные отчёты Surefire:
- `target/surefire-reports/`

