package ru.urfu.fadeev.geometry.ui;

import ru.urfu.fadeev.geometry.exception.InvalidShapeParameterException;
import ru.urfu.fadeev.geometry.model.Circle;
import ru.urfu.fadeev.geometry.model.Rectangle;
import ru.urfu.fadeev.geometry.model.Shape;
import ru.urfu.fadeev.geometry.model.ShapeType;

public class ShapeInput {
    private final ConsoleInput input;

    public ShapeInput(ConsoleInput input) {
        this.input = input;
    }

    public Shape readShape() {
        while (true) {
            printShapeMenu();
            String choice = input.readLine("Выберите фигуру: ");
            if (choice == null || choice.equals("0")) {
                return null;
            }
            ShapeType type;
            switch (choice) {
                case "1" -> type = ShapeType.CIRCLE;
                case "2" -> type = ShapeType.RECTANGLE;
                default -> {
                    System.out.println("Ошибка: неизвестная фигура.");
                    continue;
                }
            }
            return readParameters(type);
        }
    }

    private Shape readParameters(ShapeType type) {
        while (true) {
            try {
                return switch (type) {
                    case CIRCLE -> readCircle();
                    case RECTANGLE -> readRectangle();
                };
            } catch (InvalidShapeParameterException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private Circle readCircle() {
        Double radius = input.readNumber("Введите радиус (q - отмена): ");
        return radius == null ? null : new Circle(radius);
    }

    private Rectangle readRectangle() {
        Double width = input.readNumber("Введите ширину (q - отмена): ");
        if (width == null) {
            return null;
        }
        Double height = input.readNumber("Введите высоту (q - отмена): ");
        return height == null ? null : new Rectangle(width, height);
    }

    private void printShapeMenu() {
        System.out.println("\n=== ВЫБОР ФИГУРЫ ===");
        System.out.println("1. Круг");
        System.out.println("2. Прямоугольник");
        System.out.println("0. Возврат в главное меню");
    }
}
