package ru.urfu.fadeev.geometry.model;

// Запись хранит неизменяемый результат расчета, без ссылки на исходную фигуру.
// record не может наследовать Shape: его родитель — java.lang.Record.
// Записи неявно final, но могут реализовывать интерфейсы.
public record Calculation(ShapeType type, String description, double area)
        implements Comparable<Calculation> {

    public Calculation {
        if (type == null) {
            throw new IllegalArgumentException("Тип фигуры не может быть null");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание расчета не может быть пустым");
        }
        if (area <= 0 || !Double.isFinite(area)) {
            throw new IllegalArgumentException("Некорректная площадь");
        }
    }

    // Сравниваем только площади; equals записи сравнивает все ее компоненты.
    @Override
    public int compareTo(Calculation other) {
        return Double.compare(area, other.area);
    }
}
