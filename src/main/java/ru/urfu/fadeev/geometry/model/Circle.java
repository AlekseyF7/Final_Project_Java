package ru.urfu.fadeev.geometry.model;

import java.util.Objects;

import ru.urfu.fadeev.geometry.exception.InvalidShapeParameterException;

public class Circle extends Shape {

    private final double radius;

    public Circle(double radius) {
        super(ShapeType.CIRCLE);

        double area = Math.PI * radius * radius;
        if (radius <= 0 || !Double.isFinite(radius)
                || area <= 0 || !Double.isFinite(area)) {
            throw new InvalidShapeParameterException(
                    "Некорректный радиус: требуется положительное конечное число "
                            + "с положительной конечной площадью круга.");
        }

        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }

    @Override
    public double calculateArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public String toString() {
        return super.toString() + ", радиус: " + radius;
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }

        Circle other = (Circle) obj;

        return Double.compare(radius, other.radius) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), radius);
    }
}
