package ru.urfu.fadeev.geometry.ui;

import ru.urfu.fadeev.geometry.exception.HistoryFullException;
import ru.urfu.fadeev.geometry.exception.InvalidShapeParameterException;
import ru.urfu.fadeev.geometry.model.Circle;
import ru.urfu.fadeev.geometry.model.Rectangle;
import ru.urfu.fadeev.geometry.service.CalculationHistory;

public class ExceptionDemonstration {
    public void run() {
        System.out.println("\n=== ДЕМОНСТРАЦИЯ ИСКЛЮЧЕНИЙ ===");
        showInvalidNumber();
        showInvalidCapacity();
        showInvalidIndex();
        showInvalidShape("отрицательный радиус", () -> new Circle(-5));
        showInvalidShape("нулевая ширина", () -> new Rectangle(0, 10));
        showFullHistory();
        System.out.println("Ошибки обработаны. Программа продолжает работу.");
    }

    private void showInvalidNumber() {
        System.out.println("NumberFormatException: текст вместо числа.");
        try {
            Double.parseDouble("abc");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число, например 2.5.");
        }
    }

    private void showInvalidCapacity() {
        System.out.println("IllegalArgumentException: недопустимая вместимость истории.");
        try {
            new CalculationHistory(0);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void showInvalidIndex() {
        System.out.println("IndexOutOfBoundsException: отсутствующий расчет.");
        CalculationHistory demoHistory = new CalculationHistory(1);
        try {
            demoHistory.get(0);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void showInvalidShape(String reason, Runnable createShape) {
        System.out.println("InvalidShapeParameterException (RuntimeException): " + reason + ".");
        try {
            createShape.run();
        } catch (InvalidShapeParameterException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void showFullHistory() {
        System.out.println("HistoryFullException (Exception): переполнение истории.");
        CalculationHistory demoHistory = new CalculationHistory(1);
        try {
            demoHistory.add(new Circle(2));
            demoHistory.add(new Rectangle(3, 4));
        } catch (HistoryFullException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
        System.out.println("После отказа в истории осталось расчетов: " + demoHistory.size());
    }
}
