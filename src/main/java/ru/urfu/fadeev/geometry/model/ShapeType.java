package ru.urfu.fadeev.geometry.model;

public enum ShapeType {

    CIRCLE("Круг"),
    RECTANGLE("Прямоугольник");

    private final String name;

    ShapeType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
