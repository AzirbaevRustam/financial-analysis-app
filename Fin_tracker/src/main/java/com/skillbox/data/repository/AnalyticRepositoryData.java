package com.skillbox.data.repository;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.skillbox.data.model.Analytic;
import com.skillbox.exception.FileProcessingException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class AnalyticRepositoryData implements AnalyticRepository {
    private String filename;

    public AnalyticRepositoryData(String filename) {
        this.filename = filename;
    }

    @Override
    public void save(Analytic analytic) {
        if (analytic == null) {
            throw new IllegalArgumentException("Analytic cannot be null");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filename),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            mapper.findAndRegisterModules();

            String json = mapper.writeValueAsString(analytic);
            writer.write(json);
        } catch (IOException e) {
            throw new FileProcessingException("Не удалось сохранить аналитику в файл: " + filename, e);
        }
    }
}