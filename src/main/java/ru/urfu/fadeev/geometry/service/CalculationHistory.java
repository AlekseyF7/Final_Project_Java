package ru.urfu.fadeev.geometry.service;

import java.util.Arrays;
import java.util.Collections;

import ru.urfu.fadeev.geometry.exception.HistoryFullException;
import ru.urfu.fadeev.geometry.model.Calculation;
import ru.urfu.fadeev.geometry.model.Shape;

public class CalculationHistory {

    private final Calculation[] calculations;
    private int count;

    public CalculationHistory(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный размер истории");
        }

        calculations = new Calculation[capacity];
        count = 0;
    }

    public void add(Shape shape) throws HistoryFullException {
        if (shape == null) {
            throw new IllegalArgumentException(
                    "Фигура не может быть null");
        }

        if (count >= calculations.length) {
            throw new HistoryFullException(calculations.length);
        }

        calculations[count] = new Calculation(
                shape.getType(), shape.toString(), shape.calculateArea());
        count++;
    }

    public Calculation get(int index) {
        if (index < 0 || index >= count) {
            throw new IndexOutOfBoundsException(
                    "Некорректный индекс");
        }

        return calculations[index];
    }

    public int size() {
        return count;
    }

    public int getCapacity() {
        return calculations.length;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    // Копия в хронологическом порядке для сохранения в файл.
    public Calculation[] getAll() {
        return Arrays.copyOf(calculations, count);
    }

    // Сначала проверяем весь файл, чтобы не загрузить историю частично.
    public void restore(Calculation[] saved) {
        if (saved == null || saved.length > calculations.length) {
            throw new IllegalArgumentException("Некорректный размер сохраненной истории");
        }
        for (Calculation calculation : saved) {
            if (calculation == null) {
                throw new IllegalArgumentException("Сохраненный расчет не может быть null");
            }
        }
        Arrays.fill(calculations, null);
        System.arraycopy(saved, 0, calculations, 0, saved.length);
        count = saved.length;
    }

    // Получение отсортированной копии истории
    public Calculation[] getSorted(boolean ascending) {

        Calculation[] copy = Arrays.copyOf(calculations, count);

        if (ascending) {
            Arrays.sort(copy);
        } else {
            Arrays.sort(copy, Collections.reverseOrder());
        }

        return copy;
    }
}
