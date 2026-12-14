package ru.urfu.fadeev.geometry.app;

import java.nio.file.Path;
import java.util.Scanner;

import ru.urfu.fadeev.geometry.service.CalculationHistory;
import ru.urfu.fadeev.geometry.service.JsonHistoryStorage;
import ru.urfu.fadeev.geometry.ui.ConsoleInput;
import ru.urfu.fadeev.geometry.ui.Menu;
import ru.urfu.fadeev.geometry.ui.ResultPrinter;

public class GeometryApplication {
    private static final int HISTORY_CAPACITY = 100;
    private static final String DEFAULT_HISTORY_FILE = "data/history.json";

    public static void main(String[] args) {
        Path historyFile = Path.of(System.getProperty("geometry.history.file", DEFAULT_HISTORY_FILE));
        CalculationHistory history = new CalculationHistory(HISTORY_CAPACITY);
        JsonHistoryStorage storage = new JsonHistoryStorage(historyFile);

        try (ConsoleInput input = new ConsoleInput(new Scanner(System.in))) {
            Menu menu = new Menu(input, new ResultPrinter(), history, storage);
            menu.run();
        }
    }
}
