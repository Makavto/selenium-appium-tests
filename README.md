# UI-тесты Books to Scrape и Wikipedia

Для веб-тестов выбрал [Books to Scrape](https://books.toscrape.com/). В каталоге фиксированный набор книг, поэтому можно проверить, что при переходе между страницами книги не пропадают и не повторяются. Для Android взял официальное приложение Wikipedia. Здесь проверяю путь от ввода запроса до оглавления статьи.

Оба набора написаны на Java и запускаются через TestNG. Локаторы и действия вынесены в классы страниц в `src/test/java/pages`, сами проверки находятся в `src/test/java/tests`.

## Что проверяется

| Сценарий | Ожидаемый результат |
| --- | --- |
| Выбор категории Travel или Mystery | Заголовок, первая книга и число карточек соответствуют выбранной категории |
| Открытие первой книги | Полное название и цена совпадают с каталогом, код UPC соответствует книге |
| Переход на вторую страницу и обратно | Меняется номер страницы, после возврата восстанавливается исходный порядок книг |
| Переход в конец категории Mystery | На второй странице 12 книг, ссылки на следующую страницу нет. На двух страницах 32 разных названия |
| Возврат по ссылке над карточкой книги | Открывается категория Travel с исходным списком |
| Поиск Mars и Saturn в Wikipedia | Первая статья в выдаче соответствует запросу |
| Очистка запроса Venus | В поле снова видна подсказка, а запрос остался в истории поиска |
| Переход из выдачи в статью Saturn | Заголовок загруженного документа совпадает с названием планеты |
| Открытие оглавления Mars | Вверху указано название статьи, в списке есть раздел Formation |

Выбор категории и поиск планеты параметризованы через `@DataProvider`. Всего получается 6 веб-тестов и 5 мобильных.

## Запуск

Нужны JDK 17 или новее, Maven 3.9 и доступ в интернет. Зависимости Selenium 4.36.0, Appium Java Client 10.0.0 и TestNG 7.11.0 указаны в [pom.xml](pom.xml). Команды выполняются из корня проекта.

```bash
git clone https://github.com/Makavto/selenium-appium-tests.git
cd selenium-appium-tests
mvn -version
```

### Сайт

Достаточно установленного Chrome. По умолчанию браузер запускается без окна, драйвер подбирает Selenium Manager. Android SDK и Appium Server для этой части не нужны.

```bash
mvn clean test
```

Чтобы посмотреть, как выполняются сценарии, можно запустить `mvn test -Dheadless=false`. Адрес каталога задаётся через `-DbaseUrl=https://books.toscrape.com/`.

Для отдельной сборки Chrome for Testing можно явно указать пути к браузеру и соответствующему ChromeDriver.

```bash
mvn test -Dchrome.binary="/path/to/chrome" -Dwebdriver.chrome.driver="/path/to/chromedriver"
```

### Wikipedia на Android

1. Установить Node.js 22.12+ с npm 10 и Android SDK. В SDK Manager понадобятся Command-line Tools, Platform-Tools, Build-Tools, Android Emulator и образ Android 14 (API 34). Переменные `JAVA_HOME` и `ANDROID_HOME` должны указывать на JDK и Android SDK. В `PATH` нужны каталоги `platform-tools` и `emulator` из SDK.

2. В Device Manager создать эмулятор Pixel 5 с Android 14 и запустить его. Я использовал образ AOSP arm64-v8a, на компьютере с процессором Intel можно выбрать x86_64. Язык системы и основной язык Wikipedia должны быть **English**. Лучше взять отдельный эмулятор, поскольку приложение сохраняет запросы и открытые статьи между запусками.

3. Проверить, что в выводе `adb devices` у эмулятора статус `device`. Скачать [APK из архива Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk) и установить его. Ниже приведены команды для macOS и Linux с одним подключённым устройством.

   ```bash
   adb devices
   curl -fL https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk -o wikipedia.apk
   adb install -r wikipedia.apk
   ```

4. Установить Appium и драйвер UiAutomator2, затем запустить сервер. Первые две команды достаточно выполнить один раз.

   ```bash
   npm install -g appium@3.9.1
   appium driver install uiautomator2@8.7.3
   appium --address 127.0.0.1 --port 4723
   ```

5. Оставить сервер запущенным. Во втором терминале запустить тесты из каталога проекта.

   ```bash
   mvn clean test -Pmobile
   ```

   Если устройств несколько, указать серийный номер из `adb devices`, например `mvn test -Pmobile -Dudid=emulator-5554`. Адрес сервера можно изменить через `-Dappium.url=http://127.0.0.1:4723`.

Перед каждым мобильным тестом создаётся новая сессия Appium и перезапускается приложение. Данные Wikipedia сохраняются. При первом запуске тест проходит вводные экраны и закрывает предложение добавить виджет.

### Общий прогон и отчёт

При работающем эмуляторе и сервере Appium оба набора запускаются одной командой.

```bash
mvn clean test -Pall
```

После выполнения открыть в браузере `target/surefire-reports/index.html`. В этом же каталоге есть одностраничный отчёт `emailable-report.html`. [Пример отчёта TestNG](report.html) можно скачать и открыть локально.

В контрольном прогоне прошли все 11 тестов. Пропущенных сценариев нет.

Проверено на macOS с JDK 21, Maven 3.9.9, Chrome for Testing и ChromeDriver 159.0.8154.112. Для мобильной части использовал эмулятор Pixel 5 с Android 14, Wikipedia 50626-r-2026-12-16, Node.js 22.23.5, Appium 3.9.1 и UiAutomator2 8.7.3.

На Mac с Apple Silicon эмулятор с автоматическим выбором графики однажды перезагрузился при открытии статьи. Для контрольного прогона запускал его с программным рендерингом и 4 ГБ памяти. Вместо `WikiApi34` нужно подставить имя своего устройства из `emulator -list-avds`.

```bash
emulator -avd WikiApi34 -no-snapshot -gpu swiftshader -feature -Vulkan -memory 4096
```
