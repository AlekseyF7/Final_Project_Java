package ru.urfu.fadeev.geometry.model;

import java.util.Objects;

public abstract class Shape implements Comparable<Shape> {

    private final ShapeType type;

    protected Shape(ShapeType type) {
        if (type == null) {
            throw new IllegalArgumentException(
                    "Тип фигуры не может быть null");
        }

        this.type = type;
    }

    public ShapeType getType() {
        return type;
    }

    public String getName() {
        return type.getName();
    }

    public abstract double calculateArea();

    // Равная площадь не обязательно означает равенство фигур по equals().
    @Override
    public int compareTo(Shape other) {
        return Double.compare(
                this.calculateArea(),
                other.calculateArea()
        );
    }

    @Override
    public String toString() {
        return "Фигура: " + type.getName();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Shape other = (Shape) obj;

        return type == other.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type);
    }
}
