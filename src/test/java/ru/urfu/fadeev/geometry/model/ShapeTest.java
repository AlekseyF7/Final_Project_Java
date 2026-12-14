package ru.urfu.fadeev.geometry.model;

import org.junit.jupiter.api.Test;

import ru.urfu.fadeev.geometry.exception.InvalidShapeParameterException;

import static org.junit.jupiter.api.Assertions.*;

class ShapeTest {
    @Test
    void calculatesAreaThroughCommonParentType() {
        Shape[] shapes = {new Circle(2), new Rectangle(3, 4)};
        assertEquals(Math.PI * 4, shapes[0].calculateArea());
        assertEquals(12, shapes[1].calculateArea());
        assertEquals(ShapeType.CIRCLE, shapes[0].getType());
        assertEquals(ShapeType.RECTANGLE, shapes[1].getType());
    }

    @Test
    void rejectsInvalidSizesAndAreaOverflow() {
        for (double value : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY, Double.MAX_VALUE}) {
            assertThrows(InvalidShapeParameterException.class, () -> new Circle(value));
            assertThrows(InvalidShapeParameterException.class, () -> new Rectangle(value, 2));
            assertThrows(InvalidShapeParameterException.class, () -> new Rectangle(2, value));
        }
    }

    @Test
    void rejectsAreaThatUnderflowsToZero() {
        assertThrows(InvalidShapeParameterException.class, () -> new Circle(Double.MIN_VALUE));
        assertThrows(InvalidShapeParameterException.class,
                () -> new Rectangle(Double.MIN_VALUE, Double.MIN_VALUE));
    }

    @Test
    void equalFiguresHaveEqualHashesAndDescribeTheirDimensions() {
        Circle circle = new Circle(2);
        assertEquals(circle, new Circle(2));
        assertEquals(circle.hashCode(), new Circle(2).hashCode());
        assertNotEquals(circle, new Circle(3));
        assertNotEquals(circle, new Rectangle(2, 2));
        assertNotEquals(circle, null);
        assertNotEquals(circle, "Круг");
        assertTrue(circle.toString().contains("радиус: 2.0"));

        Rectangle rectangle = new Rectangle(3, 4);
        assertEquals(rectangle, new Rectangle(3, 4));
        assertEquals(rectangle.hashCode(), new Rectangle(3, 4).hashCode());
        assertNotEquals(rectangle, new Rectangle(4, 3));
        assertTrue(rectangle.toString().contains("ширина: 3.0, высота: 4.0"));
    }

    @Test
    void comparisonUsesAreaWhileEqualityUsesDimensions() {
        Shape first = new Rectangle(2, 6);
        Shape second = new Rectangle(3, 4);
        Shape circle = new Circle(2);
        assertEquals(0, first.compareTo(second));
        assertNotEquals(first, second);
        assertTrue(circle.compareTo(first) > 0);
        assertTrue(first.compareTo(circle) < 0);
    }

    @Test
    void recordValidatesComponentsAndComparesArea() {
        Calculation first = new Calculation(ShapeType.CIRCLE, "Круг", 12);
        Calculation second = new Calculation(ShapeType.RECTANGLE, "Прямоугольник", 12);
        assertEquals(0, first.compareTo(second));
        assertNotEquals(first, second);
        assertEquals(first, new Calculation(ShapeType.CIRCLE, "Круг", 12));
        assertThrows(IllegalArgumentException.class, () -> new Calculation(null, "x", 1));
        assertThrows(IllegalArgumentException.class, () -> new Calculation(ShapeType.CIRCLE, " ", 1));
        for (double area : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Calculation(ShapeType.CIRCLE, "x", area));
        }
    }
}
