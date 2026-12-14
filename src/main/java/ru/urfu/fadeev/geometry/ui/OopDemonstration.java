package ru.urfu.fadeev.geometry.ui;

import java.util.Arrays;

import ru.urfu.fadeev.geometry.exception.HistoryFullException;
import ru.urfu.fadeev.geometry.model.Calculation;
import ru.urfu.fadeev.geometry.model.Circle;
import ru.urfu.fadeev.geometry.model.Rectangle;
import ru.urfu.fadeev.geometry.model.Shape;
import ru.urfu.fadeev.geometry.model.ShapeType;
import ru.urfu.fadeev.geometry.service.CalculationHistory;

public class OopDemonstration {
    private final ResultPrinter printer;

    public OopDemonstration(ResultPrinter printer) {
        this.printer = printer;
    }

    public void run() {
        Shape circle = new Circle(5);
        Shape rectangle = new Rectangle(4, 6);
        Shape[] shapes = {circle, rectangle, new Circle(3), new Rectangle(10, 2)};

        showPolymorphism(shapes);
        showObjectMethods(circle, rectangle);
        showComparison(circle, rectangle);
        showSorting(shapes);
        showRecord(circle);
        showRecordHistory(circle, rectangle);
    }

    private void showPolymorphism(Shape[] shapes) {
        System.out.println("\n=== ДЕМОНСТРАЦИЯ ООП ===");
        System.out.println("Shape — абстрактный класс с общими данными и методом calculateArea().");
        System.out.println("Создать new Shape нельзя. Circle и Rectangle реализуют вычисление площади.");
        System.out.println("Поля размеров закрыты (private final): это инкапсуляция.");
        System.out.println("В массиве Shape[] хранятся наследники Shape: это полиморфизм.");
        printer.printShapes(shapes);
    }

    private void showObjectMethods(Shape circle, Shape rectangle) {
        Shape circleCopy = new Circle(5);
        System.out.println("=== toString() ===");
        System.out.println(circle);
        System.out.println("\n=== equals() ===");
        System.out.println("Одинаковые круги: " + circle.equals(circleCopy));
        System.out.println("Разные круги: " + circle.equals(new Circle(7)));
        System.out.println("Круг и прямоугольник: " + circle.equals(rectangle));
        System.out.println("\n=== hashCode() ===");
        System.out.println("Хеш первого круга: " + circle.hashCode());
        System.out.println("Хеш второго круга: " + circleCopy.hashCode());
        System.out.println("Хеш-коды равны: " + (circle.hashCode() == circleCopy.hashCode()));
    }

    private void showComparison(Shape circle, Shape rectangle) {
        System.out.println("\n=== compareTo() ===");
        System.out.println("Comparable<Shape> задает естественный порядок фигур по площади.");
        System.out.println("compareTo(): отрицательное число — меньше, 0 — равные площади,");
        System.out.println("положительное число — больше. Arrays.sort использует этот метод.");
        System.out.println("Круг и прямоугольник: " + circle.compareTo(rectangle));
        System.out.println("Прямоугольник и круг: " + rectangle.compareTo(circle));
        System.out.println("Одинаковые круги: " + circle.compareTo(new Circle(5)));

        Shape firstRectangle = new Rectangle(2, 6);
        Shape secondRectangle = new Rectangle(3, 4);
        System.out.println("Равные площади при разных размерах: compareTo = "
                + firstRectangle.compareTo(secondRectangle)
                + ", equals = " + firstRectangle.equals(secondRectangle));
        System.out.println("equals сравнивает тип и размеры, а compareTo — только площадь.");
    }

    private void showSorting(Shape[] shapes) {
        System.out.println("\n=== СОРТИРОВКА МАССИВА ===");
        Arrays.sort(shapes);
        printer.printShapes(shapes);
    }

    private void showRecord(Shape shape) {
        System.out.println("\n=== ENUM И RECORD ===");
        for (ShapeType type : ShapeType.values()) {
            System.out.println(type + " — " + type.getName());
        }
        System.out.println("Calculation — неизменяемая запись результата расчета.");
        System.out.println("Ее компоненты: enum, String и double — также неизменяемы.");
        System.out.println("record наследует java.lang.Record, поэтому не может наследовать Shape.");
        System.out.println("record неявно final: создавать его наследников нельзя.");
        System.out.println("Calculation реализует интерфейс Comparable<Calculation>.");
        System.out.println("equals, hashCode и toString записи генерируются автоматически.");

        Calculation first = new Calculation(shape.getType(), shape.toString(), shape.calculateArea());
        Calculation copy = new Calculation(shape.getType(), shape.toString(), shape.calculateArea());
        System.out.println("toString записи: " + first);
        System.out.println("Равные записи: " + first.equals(copy));
        System.out.println("Хеш-коды записей равны: " + (first.hashCode() == copy.hashCode()));
        System.out.println("compareTo равных записей: " + first.compareTo(copy));
    }

    private void showRecordHistory(Shape circle, Shape rectangle) {
        CalculationHistory demoHistory = new CalculationHistory(2);
        try {
            demoHistory.add(circle);
            demoHistory.add(rectangle);
        } catch (HistoryFullException e) {
            System.out.println("Ошибка: " + e.getMessage());
            return;
        }
        System.out.println("Записи по возрастанию площади:");
        printer.printCalculations(demoHistory.getSorted(true));
        System.out.println("Первый расчет в исходной истории: " + demoHistory.get(0).type().getName());
    }
}
