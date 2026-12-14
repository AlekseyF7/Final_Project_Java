package ru.urfu.fadeev.geometry.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.urfu.fadeev.geometry.exception.HistoryFullException;
import ru.urfu.fadeev.geometry.model.Calculation;
import ru.urfu.fadeev.geometry.model.Circle;
import ru.urfu.fadeev.geometry.model.Rectangle;
import ru.urfu.fadeev.geometry.model.ShapeType;

import static org.junit.jupiter.api.Assertions.*;

class JsonHistoryStorageTest {
    @TempDir
    Path directory;

    private Calculation circle() {
        return new Calculation(ShapeType.CIRCLE, "Круг, радиус: 2.0", Math.PI * 4);
    }

    @Test
    void firstLaunchHasEmptyHistoryAndDoesNotCreateFile() throws IOException {
        Path file = directory.resolve("data/history.json");
        assertEquals(0, new JsonHistoryStorage(file).load().length);
        assertFalse(Files.exists(file));
    }

    @Test
    void savesRecordsAndLoadsThemWithAnotherStorageInstance() throws IOException {
        Path file = directory.resolve("nested/history.json");
        Calculation[] expected = {circle(),
                new Calculation(ShapeType.RECTANGLE, "Прямоугольник, ширина: 3, высота: 4", 12)};
        new JsonHistoryStorage(file).save(expected);
        assertArrayEquals(expected, new JsonHistoryStorage(file).load());
        assertTrue(Files.readString(file).contains("Прямоугольник"));
    }

    @Test
    void savesAnEmptyHistory() throws IOException {
        Path file = directory.resolve("history.json");
        JsonHistoryStorage storage = new JsonHistoryStorage(file);
        storage.save(new Calculation[0]);
        assertEquals(0, storage.load().length);
    }

    @Test
    void nextSaveReplacesPreviousContentsWithoutAppendingDuplicates() throws IOException {
        Path file = directory.resolve("history.json");
        JsonHistoryStorage storage = new JsonHistoryStorage(file);
        storage.save(new Calculation[]{circle(), circle()});
        storage.save(new Calculation[]{circle()});
        assertArrayEquals(new Calculation[]{circle()}, storage.load());
        try (var files = Files.list(directory)) {
            assertEquals(1, files.count(), "Temporary files should be removed");
        }
    }

    @Test
    void rejectsMalformedOrInvalidJsonWithoutChangingIt() throws IOException {
        Path file = directory.resolve("history.json");
        JsonHistoryStorage storage = new JsonHistoryStorage(file);
        String[] invalid = {
                "", "broken", "null", "{}", "[null]", "[] []",
                "[{\"type\":0,\"description\":\"x\",\"area\":1}]",
                "[{\"type\":\"CIRCLE\",\"description\":\"x\",\"area\":0}]",
                "[{\"type\":\"TRIANGLE\",\"description\":\"x\",\"area\":1}]",
                "[{\"type\":\"CIRCLE\",\"description\":\"x\"}]",
                "[{\"type\":\"CIRCLE\",\"description\":\"x\",\"area\":null}]",
                "[{\"type\":null,\"description\":\"x\",\"area\":1}]",
                "[{\"type\":\"CIRCLE\",\"description\":\" \",\"area\":1}]",
                "[{\"type\":\"CIRCLE\",\"description\":\"x\",\"area\":-1}]",
                "[{\"type\":\"CIRCLE\",\"description\":\"x\",\"area\":1e999}]"
        };
        for (String json : invalid) {
            Files.writeString(file, json);
            assertThrows(IOException.class, storage::load, json);
            assertEquals(json, Files.readString(file));
        }
    }

    @Test
    void reportsReadErrorForDirectoryInsteadOfFile() {
        assertThrows(IOException.class, () -> new JsonHistoryStorage(directory).load());
    }

    @Test
    void invalidSaveDoesNotOverwriteExistingHistory() throws IOException {
        JsonHistoryStorage storage = new JsonHistoryStorage(directory.resolve("history.json"));
        Calculation[] original = {circle()};
        storage.save(original);
        assertThrows(IllegalArgumentException.class, () -> storage.save(null));
        assertThrows(IllegalArgumentException.class, () -> storage.save(new Calculation[]{null}));
        assertArrayEquals(original, storage.load());
    }

    @Test
    void reportsWriteErrorWhenParentIsAFile() throws IOException {
        Path parent = directory.resolve("not-a-directory");
        Files.writeString(parent, "existing data");
        JsonHistoryStorage storage = new JsonHistoryStorage(parent.resolve("history.json"));
        assertThrows(IOException.class, () -> storage.save(new Calculation[]{circle()}));
        assertEquals("existing data", Files.readString(parent));
    }

    @Test
    void failedReplacementKeepsExistingTarget() throws IOException {
        Path target = directory.resolve("history.json");
        Files.createDirectory(target);
        Files.writeString(target.resolve("keep.txt"), "keep");
        assertThrows(IOException.class,
                () -> new JsonHistoryStorage(target).save(new Calculation[]{circle()}));
        assertEquals("keep", Files.readString(target.resolve("keep.txt")));
        try (var files = Files.list(directory)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void loadedHistoryKeepsItsOrderAfterBothSorts() throws IOException, HistoryFullException {
        Path file = directory.resolve("history.json");
        CalculationHistory history = new CalculationHistory(3);
        history.add(new Circle(2));
        history.add(new Circle(1));
        history.add(new Rectangle(3, 4));
        Calculation[] original = history.getAll();
        JsonHistoryStorage storage = new JsonHistoryStorage(file);
        storage.save(original);
        CalculationHistory restored = new CalculationHistory(3);
        restored.restore(new JsonHistoryStorage(file).load());
        assertArrayEquals(original, restored.getAll());
        assertArrayEquals(new double[]{Math.PI, 12, Math.PI * 4},
                Arrays.stream(restored.getSorted(true)).mapToDouble(Calculation::area).toArray());
        assertArrayEquals(new double[]{Math.PI * 4, 12, Math.PI},
                Arrays.stream(restored.getSorted(false)).mapToDouble(Calculation::area).toArray());
        assertArrayEquals(original, restored.getAll());
        assertArrayEquals(original, storage.load());
        Calculation[] copy = restored.getAll();
        copy[0] = null;
        assertArrayEquals(original, restored.getAll());
    }

    @Test
    void invalidRestoreDoesNotPartiallyReplaceHistory() throws HistoryFullException {
        CalculationHistory history = new CalculationHistory(2);
        history.add(new Circle(2));
        Calculation[] original = history.getAll();
        assertThrows(IllegalArgumentException.class, () -> history.restore(null));
        assertThrows(IllegalArgumentException.class,
                () -> history.restore(new Calculation[]{circle(), null}));
        assertThrows(IllegalArgumentException.class,
                () -> history.restore(new Calculation[]{circle(), circle(), circle()}));
        assertArrayEquals(original, history.getAll());
    }

    @Test
    void fullRestoredHistoryStillEnforcesItsCapacity() throws IOException {
        Path file = directory.resolve("history.json");
        JsonHistoryStorage storage = new JsonHistoryStorage(file);
        storage.save(new Calculation[]{circle()});
        CalculationHistory history = new CalculationHistory(1);
        history.restore(storage.load());
        assertThrows(HistoryFullException.class, () -> history.add(new Rectangle(3, 4)));
        assertArrayEquals(new Calculation[]{circle()}, history.getAll());
    }
}
