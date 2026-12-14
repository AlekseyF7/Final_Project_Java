package ru.urfu.fadeev.geometry.ui;

import java.util.Scanner;

public class ConsoleInput implements AutoCloseable {
    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    // null означает конец ввода.
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    // null означает отмену или конец ввода. Проверку размеров выполняют сами фигуры.
    public Double readNumber(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null || value.equalsIgnoreCase("q")) {
                return null;
            }
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число.");
            }
        }
    }

    @Override
    public void close() {
        scanner.close();
    }
}
