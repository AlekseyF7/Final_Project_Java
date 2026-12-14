package ru.urfu.fadeev.geometry.ui;

import ru.urfu.fadeev.geometry.model.Calculation;
import ru.urfu.fadeev.geometry.model.Shape;

public class ResultPrinter {
    public void printShape(Shape shape) {
        System.out.println(shape);
        printArea(shape.calculateArea());
    }

    public void printCalculation(Calculation calculation) {
        System.out.println("Тип: " + calculation.type().getName());
        System.out.println(calculation.description());
        printArea(calculation.area());
    }

    public void printShapes(Shape[] shapes) {
        for (Shape shape : shapes) {
            printShape(shape);
            System.out.println();
        }
    }

    public void printCalculations(Calculation[] calculations) {
        for (Calculation calculation : calculations) {
            printCalculation(calculation);
            System.out.println();
        }
    }

    private void printArea(double area) {
        System.out.printf("Площадь: %.2f%n", area);
    }
}
