# Library

## Сборка

```bash
mvn clean package
```

## Запуск

```bash
java "-Dapp.config=config/dev.properties" -jar target/library-project-1.0-SNAPSHOT.jar
java "-Dapp.config=config/test.properties" -jar target/library-project-1.0-SNAPSHOT.jar
```

Выход из приложения: команда `quit`.

Дымовой сценарий без интерактивного ввода (используется Jenkins):

```bash
java "-Dapp.config=config/dev.properties" -Dapp.demo=true -jar target/library-project-1.0-SNAPSHOT.jar
```

## Проверка конфигурации

```bash
java "-Dapp.config=config/dev.properties" -cp target/library-project-1.0-SNAPSHOT.jar org.library.config.ApplicationConfig
```

## Секрет для продления срока

Windows PowerShell:

```powershell
$env:LIBRARY_EXTENSION_SECRET="fake-secret"
```

Windows cmd:

```bat
set LIBRARY_EXTENSION_SECRET=fake-secret
```

Linux/macOS:

```bash
export LIBRARY_EXTENSION_SECRET=fake-secret
```

## Проверки

```bash
mvn test
mvn checkstyle:check
```
