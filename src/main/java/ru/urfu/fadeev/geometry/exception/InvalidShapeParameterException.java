package ru.urfu.fadeev.geometry.exception;

// Непроверяемое исключение: размеры фигуры нарушают правила модели.
public class InvalidShapeParameterException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InvalidShapeParameterException(String message) {
        super(message);
    }
}
