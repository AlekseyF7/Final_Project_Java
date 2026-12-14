package ru.urfu.fadeev.geometry.model;

public enum ShapeType {

    CIRCLE(1, "Круг"),
    RECTANGLE(2, "Прямоугольник");

    private final int menuNumber;
    private final String name;

    ShapeType(int menuNumber, String name) {
        this.menuNumber = menuNumber;
        this.name = name;
    }

    public int getMenuNumber() {
        return menuNumber;
    }

    public String getName() {
        return name;
    }

    public static ShapeType fromMenuChoice(String choice) {
        for (ShapeType type : values()) {
            if (Integer.toString(type.menuNumber).equals(choice)) {
                return type;
            }
        }
        return null;
    }
}
