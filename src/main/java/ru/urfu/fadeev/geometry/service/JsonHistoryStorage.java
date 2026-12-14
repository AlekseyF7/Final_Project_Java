package ru.urfu.fadeev.geometry.service;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import ru.urfu.fadeev.geometry.model.Calculation;

public class JsonHistoryStorage {
    private final Path file;
    private final ObjectMapper mapper;

    public JsonHistoryStorage(Path file) {
        this.file = file.toAbsolutePath();
        mapper = new ObjectMapper();
        mapper.enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES);
        mapper.enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);
        mapper.enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        mapper.enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS);
    }

    public Calculation[] load() throws IOException {
        byte[] json;
        try {
            json = Files.readAllBytes(file);
        } catch (NoSuchFileException e) {
            // При первом запуске истории еще нет.
            return new Calculation[0];
        }
        Calculation[] calculations = mapper.readValue(json, Calculation[].class);
        if (calculations == null) {
            throw new IOException("В файле ожидается массив расчетов, а не null.");
        }
        for (Calculation calculation : calculations) {
            if (calculation == null) {
                throw new IOException("В истории обнаружен расчет null.");
            }
        }
        return calculations;
    }

    public void save(Calculation[] calculations) throws IOException {
        if (calculations == null) {
            throw new IllegalArgumentException("История не может быть null");
        }
        for (Calculation calculation : calculations) {
            if (calculation == null) {
                throw new IllegalArgumentException("Расчет не может быть null");
            }
        }
        // Записываем готовый JSON во временный файл перед заменой старой истории.
        byte[] json = mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(calculations);
        Path directory = file.getParent();
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, "history-", ".tmp");
        try {
            Files.write(temporary, json);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
