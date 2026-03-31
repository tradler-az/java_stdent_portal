package com.chuka.srms.dao.file;

import com.chuka.srms.util.FileUtil;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * ============================================================
 * LAYER: Data Access Layer (DAO Layer) — File-based Persistence
 * FILE:  AbstractFileDao.java
 * ============================================================
 *
 * This is the BASE CLASS for all file-based DAOs (DAO = Data Access Object).
 * It provides SHARED CSV file read/write operations using generics so that
 * each concrete DAO (FileStudentDao, FileCourseDao, etc.) doesn't have to
 * duplicate the same file I/O code.
 *
 * How it works (Generic Template Pattern):
 * - Each concrete DAO passes in three "function references" when constructing:
 *     parser      → how to convert a CSV line into a Java object (e.g. Student::fromString)
 *     serializer  → how to convert a Java object back to a CSV line (e.g. Student::toString)
 *     idExtractor → how to get the unique ID from the object (e.g. Student::getStudentId)
 *
 * - addEntity:    appends a new CSV line to the file (uses FileUtil.appendLine).
 * - updateEntity: reads all lines, replaces the matching one, writes all back.
 * - deleteEntity: reads all lines, removes the matching one, writes all back.
 * - findEntityById: streams all entities and returns the first matching ID.
 * - findBy:      filters entities by any custom predicate.
 * - readEntities: reads all non-blank lines from file and parses each one.
 *
 * File I/O (PDF Section 5.1):
 *   All operations use java.nio.file.Files (NIO.2) via the FileUtil utility,
 *   as required by the assignment.
 */
abstract class AbstractFileDao<T> {
    protected final Path dataDir;
    private final Path filePath;
    private final Function<String, T> parser;
    private final Function<T, String> serializer;
    private final Function<T, String> idExtractor;

    protected AbstractFileDao(Path dataDir, Path filePath, Function<String, T> parser, Function<T, String> serializer,
                              Function<T, String> idExtractor) {
        this.dataDir = dataDir;
        this.filePath = filePath;
        this.parser = parser;
        this.serializer = serializer;
        this.idExtractor = idExtractor;
    }

    protected void addEntity(T entity) throws IOException {
        FileUtil.appendLine(filePath, serializer.apply(entity));
    }

    protected void updateEntity(T entity) throws IOException {
        List<T> all = readEntities();
        List<String> lines = new ArrayList<>();
        boolean updated = false;
        for (T current : all) {
            if (idExtractor.apply(current).equals(idExtractor.apply(entity))) {
                lines.add(serializer.apply(entity));
                updated = true;
            } else {
                lines.add(serializer.apply(current));
            }
        }
        if (!updated) {
            throw new IllegalArgumentException("Record not found: " + idExtractor.apply(entity));
        }
        FileUtil.writeAllLines(filePath, lines);
    }

    protected void deleteEntity(String id) throws IOException {
        List<T> all = readEntities();
        List<String> lines = new ArrayList<>();
        boolean removed = false;
        for (T entity : all) {
            if (idExtractor.apply(entity).equals(id)) {
                removed = true;
            } else {
                lines.add(serializer.apply(entity));
            }
        }
        if (!removed) {
            throw new IllegalArgumentException("Record not found: " + id);
        }
        FileUtil.writeAllLines(filePath, lines);
    }

    protected Optional<T> findEntityById(String id) throws IOException {
        return readEntities().stream().filter(entity -> idExtractor.apply(entity).equals(id)).findFirst();
    }

    protected List<T> findBy(Predicate<T> predicate) throws IOException {
        return readEntities().stream().filter(predicate).toList();
    }

    protected List<T> readEntities() throws IOException {
        List<T> entities = new ArrayList<>();
        for (String line : FileUtil.readAllLines(filePath)) {
            if (!line.isBlank()) {
                entities.add(parser.apply(line));
            }
        }
        return entities;
    }
}
