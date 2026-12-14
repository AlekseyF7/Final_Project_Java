# Final_Project_Java
3rd-semester project for the course Modern Programming Languages: Java

Консольный калькулятор площадей круга и прямоугольника. Историю можно
просмотреть и отсортировать по площади. Jackson сохраняет её в JSON.

## Сборка и запуск

Нужна Java 17 или новее. Выполни в корне репозитория:

```bash
./mvnw clean verify
java -jar target/geometry-calculator.jar
```

На Windows для сборки используй `mvnw.cmd clean verify`. При первой сборке
Maven Wrapper скачает Maven и зависимости.

Пункт `1` запускает новый расчёт, `4` показывает историю, `5` сортирует её копию.
Пункты `6` и `7` показывают ООП и исключения. История загружается при запуске
и сохраняется в `data/history.json` после нового расчёта.
