package ru.urfu.fadeev.geometry.exception;

// Проверяемое исключение: вызывающий код должен обработать отказ сохранения.
public class HistoryFullException extends Exception {
    private static final long serialVersionUID = 1L;

    public HistoryFullException(int capacity) {
        super("История переполнена: можно сохранить не более " + capacity
                + " расчетов. Новый расчет не сохранен.");
    }
}
