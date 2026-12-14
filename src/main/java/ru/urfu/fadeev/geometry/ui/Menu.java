package ru.urfu.fadeev.geometry.ui;

import java.io.IOException;

import ru.urfu.fadeev.geometry.exception.HistoryFullException;
import ru.urfu.fadeev.geometry.model.Shape;
import ru.urfu.fadeev.geometry.service.CalculationHistory;
import ru.urfu.fadeev.geometry.service.JsonHistoryStorage;

public class Menu {
    private final ConsoleInput input;
    private final ShapeInput shapeInput;
    private final ResultPrinter printer;
    private final CalculationHistory history;
    private final JsonHistoryStorage storage;
    private final OopDemonstration oopDemonstration;
    private final ExceptionDemonstration exceptionDemonstration;

    public Menu(ConsoleInput input, ResultPrinter printer,
                CalculationHistory history, JsonHistoryStorage storage) {
        this.input = input;
        this.shapeInput = new ShapeInput(input);
        this.printer = printer;
        this.history = history;
        this.storage = storage;
        this.oopDemonstration = new OopDemonstration(printer);
        this.exceptionDemonstration = new ExceptionDemonstration();
    }

    public void run() {
        if (!loadHistory()) {
            return;
        }
        boolean running = true;
        while (running) {
            printMenu();
            String choice = input.readLine("Выберите пункт: ");
            if (choice == null) {
                break;
            }
            switch (choice) {
                case "1" -> calculate();
                case "2" -> showProgramInfo();
                case "3" -> showDeveloperInfo();
                case "4" -> showHistory();
                case "5" -> sortHistory();
                case "6" -> oopDemonstration.run();
                case "7" -> exceptionDemonstration.run();
                case "0" -> running = false;
                default -> System.out.println("Ошибка: выберите пункт от 0 до 7.");
            }
        }
        System.out.println("Программа завершена.");
    }

    private boolean loadHistory() {
        try {
            history.restore(storage.load());
            System.out.println("Загружено расчетов: " + history.size());
            return true;
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Ошибка загрузки истории: " + e.getMessage());
            System.out.println("Программа завершена. Исправьте файл истории или укажите другой файл.");
            return false;
        }
    }

    private void calculate() {
        Shape shape = shapeInput.readShape();
        if (shape == null) {
            return;
        }
        printer.printShape(shape);
        try {
            history.add(shape);
            storage.save(history.getAll());
            System.out.println("История сохранена в JSON.");
        } catch (HistoryFullException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Ошибка сохранения истории: " + e.getMessage());
            System.out.println("Новый расчет остался только в памяти текущего запуска. "
                    + "При следующем успешном сохранении будет записана вся история.");
        }
    }

    private void showHistory() {
        if (checkEmptyHistory()) {
            return;
        }
        System.out.println("\n=== ИСТОРИЯ РАСЧЕТОВ ===");
        for (int i = 0; i < history.size(); i++) {
            System.out.println("\nРасчет №" + (i + 1));
            printer.printCalculation(history.get(i));
        }
        System.out.println("\nВсего расчетов: " + history.size());
    }

    private void sortHistory() {
        if (checkEmptyHistory()) {
            return;
        }
        while (true) {
            System.out.println("\n=== СОРТИРОВКА ИСТОРИИ ===");
            System.out.println("1. По возрастанию площади");
            System.out.println("2. По убыванию площади");
            System.out.println("0. Назад");
            String choice = input.readLine("Выберите пункт: ");
            if (choice == null || choice.equals("0")) {
                return;
            }
            if (!choice.equals("1") && !choice.equals("2")) {
                System.out.println("Ошибка: неизвестный пункт.");
                continue;
            }
            System.out.println("\n=== РЕЗУЛЬТАТ СОРТИРОВКИ ===");
            printer.printCalculations(history.getSorted(choice.equals("1")));
            return;
        }
    }

    private boolean checkEmptyHistory() {
        if (history.isEmpty()) {
            System.out.println("История расчетов пуста.");
            return true;
        }
        return false;
    }

    private void printMenu() {
        System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
        System.out.println("1. Выполнить расчет");
        System.out.println("2. Информация о программе");
        System.out.println("3. Информация о разработчике");
        System.out.println("4. История расчетов");
        System.out.println("5. Сортировка истории");
        System.out.println("6. Демонстрация ООП, enum и record");
        System.out.println("7. Демонстрация исключений");
        System.out.println("0. Выход");
    }

    private void showProgramInfo() {
        System.out.println("\n=== О ПРОГРАММЕ ===");
        System.out.println("Вычисление площадей геометрических фигур.");
        System.out.println("Круг: S = PI * r^2");
        System.out.println("Прямоугольник: S = width * height");
        System.out.println("Размеры фигур должны быть положительными конечными числами.");
        System.out.println("История хранит до " + history.getCapacity() + " расчетов.");
        System.out.println("История загружается из JSON при запуске и сохраняется после расчета.");
        System.out.println("Меню выбора фигур строится по номерам и названиям из ShapeType (enum).");
        System.out.println("Calculation (record) хранит тип, описание и площадь расчета.");
        System.out.println("Сортировка выполняется по площади через Comparable<Calculation>.");
        System.out.println("Исходный порядок истории сохраняется.");
        System.out.println("q — отмена ввода размеров. Дробные числа вводятся через точку.");
    }

    private void showDeveloperInfo() {
        System.out.println("\n=== О РАЗРАБОТЧИКЕ ===");
        System.out.println("Разработчик: Фадеев Алексей");
        System.out.println("Группа: РИ-250931");
        System.out.println("УрФУ, ИРИТ-РТФ");
        System.out.println("Направление: Прикладной ИИ");
    }
}
