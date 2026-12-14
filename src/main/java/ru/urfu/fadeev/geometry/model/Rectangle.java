package ru.urfu.fadeev.geometry.model;

import java.util.Objects;

import ru.urfu.fadeev.geometry.exception.InvalidShapeParameterException;

public class Rectangle extends Shape {

    private final double width;
    private final double height;

    public Rectangle(double width, double height) {
        super(ShapeType.RECTANGLE);

        double area = width * height;
        if (width <= 0 || height <= 0
                || !Double.isFinite(width)
                || !Double.isFinite(height)
                || area <= 0 || !Double.isFinite(area)) {
            throw new InvalidShapeParameterException(
                    "Некорректные размеры прямоугольника: ширина и высота должны быть "
                            + "положительными конечными числами с положительной конечной площадью.");
        }

        this.width = width;
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    @Override
    public double calculateArea() {
        return width * height;
    }

    @Override
    public String toString() {
        return super.toString()
                + ", ширина: " + width
                + ", высота: " + height;
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }

        Rectangle other = (Rectangle) obj;

        return Double.compare(width, other.width) == 0
                && Double.compare(height, other.height) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), width, height);
    }
}
