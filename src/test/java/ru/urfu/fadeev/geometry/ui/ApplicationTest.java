package ru.urfu.fadeev.geometry.ui;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.urfu.fadeev.geometry.app.GeometryApplication;
import ru.urfu.fadeev.geometry.model.Calculation;
import ru.urfu.fadeev.geometry.model.ShapeType;
import ru.urfu.fadeev.geometry.service.JsonHistoryStorage;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {
    @TempDir
    Path directory;
    private int launchCount;

    private String launch(String input) throws Exception {
        Path output = directory.resolve("output-" + launchCount + ".txt");
        Path errors = directory.resolve("errors-" + launchCount++ + ".txt");
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        Process process = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
                "-Duser.language=en", "-Duser.country=US", "-cp", classpath,
                GeometryApplication.class.getName())
                .directory(directory.toFile())
                .redirectOutput(output.toFile())
                .redirectError(errors.toFile())
                .start();
        try {
            try (var stdin = process.getOutputStream()) {
                stdin.write(input.getBytes(StandardCharsets.UTF_8));
            }
            assertTrue(process.waitFor(15, TimeUnit.SECONDS), "Application timed out");
            assertEquals(0, process.exitValue(), Files.readString(errors));
            assertEquals("", Files.readString(errors));
            return Files.readString(output);
        } finally {
            process.destroyForcibly();
        }
    }

    @Test
    void restoresCalculationsAcrossSeparateProgramLaunches() throws Exception {
        String output = launch("1\n9\n" + ShapeType.CIRCLE.getMenuNumber() + "\n2\n1\n"
                + ShapeType.RECTANGLE.getMenuNumber() + "\n3\n4\n0\n");
        for (ShapeType type : ShapeType.values()) {
            assertTrue(output.lines().anyMatch(line -> line.equals(type.getMenuNumber() + ". " + type.getName())));
        }
        assertTrue(output.contains("Ошибка: неизвестная фигура."));
        Path file = directory.resolve("data/history.json");
        Calculation[] original = new JsonHistoryStorage(file).load();
        assertEquals(2, original.length);
        assertEquals(ShapeType.CIRCLE, original[0].type());
        assertEquals(ShapeType.RECTANGLE, original[1].type());
        String restored = launch("4\n5\n1\n5\n2\n4\n0\n");
        assertTrue(restored.contains("Загружено расчетов: 2"));
        assertTrue(restored.contains("Всего расчетов: 2"));
        assertArrayEquals(original, new JsonHistoryStorage(file).load());
        launch("1\n1\n1\n0\n");
        assertEquals(3, new JsonHistoryStorage(file).load().length);
        assertTrue(launch("4\n0\n").contains("Загружено расчетов: 3"));
    }

    @Test
    void repeatsInputAfterErrorsAndAllowsCancellation() throws Exception {
        String output = launch("bad\n1\n1\nabc\n-1\nNaN\n2\n1\n2\n3\n q \n4\n0\n");
        assertTrue(output.contains("Ошибка: выберите пункт от 0 до 7."));
        assertTrue(output.contains("Ошибка: введите число."));
        assertTrue(output.contains("Ошибка: Некорректный радиус"));
        assertTrue(output.contains("Всего расчетов: 1"));
        assertTrue(output.contains("Программа завершена."));
        assertEquals(1, new JsonHistoryStorage(directory.resolve("data/history.json")).load().length);
    }

    @Test
    void demonstrationsDoNotChangeUserHistory() throws Exception {
        String output = launch("2\n3\n6\n7\n4\n0\n");
        assertTrue(output.contains("Фадеев Алексей"));
        assertTrue(output.contains("РИ-250931"));
        assertTrue(output.contains("Одинаковые круги: true"));
        assertTrue(output.contains("Хеш-коды равны: true"));
        assertTrue(output.contains("Равные записи: true"));
        assertTrue(output.contains("HistoryFullException (Exception)"));
        assertTrue(output.contains("Ошибка: Некорректный радиус"));
        assertTrue(output.contains("Ошибка: Некорректные размеры прямоугольника"));
        assertTrue(output.contains("История расчетов пуста."));
        assertFalse(Files.exists(directory.resolve("data/history.json")));
    }

    @Test
    void damagedHistoryIsReportedAndPreserved() throws Exception {
        Path file = directory.resolve("data/history.json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, "damaged history");
        String output = launch("1\n1\n2\n0\n");
        assertTrue(output.contains("Ошибка загрузки истории:"));
        assertFalse(output.contains("=== ГЛАВНОЕ МЕНЮ ==="));
        assertEquals("damaged history", Files.readString(file));
    }

    @Test
    void endOfInputExitsFromEveryInputStage() throws Exception {
        for (String input : new String[]{"", "1\n", "1\n1\n", "1\n2\n", "1\n2\n3\n"}) {
            assertTrue(launch(input).contains("Программа завершена."));
        }
    }
}
