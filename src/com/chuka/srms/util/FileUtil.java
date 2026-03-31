package com.chuka.srms.util;

import java.io.IOException;
import java.nio.file.*;
import java.util.Collections;
import java.util.List;

/**
 * ============================================================
 * LAYER: Utility Layer
 * FILE:  FileUtil.java
 * ============================================================
 *
 * This is a UTILITY CLASS that provides reusable methods for
 * reading from and writing to text files using Java NIO.2.
 *
 * How it works:
 * - appendLine: Safely appends a single CSV record to a file.
 *   Creates the file and its parent directories if they don't exist.
 *   Uses StandardOpenOption.APPEND so existing records are preserved.
 *
 * - readAllLines: Reads and returns all lines from a file.
 *   Returns an empty list if the file does not exist yet (handles
 *   first-run gracefully without throwing an exception).
 *
 * - writeAllLines: Replaces the entire file with a new list of lines.
 *   Used by update and delete operations: the DAO reads all records,
 *   modifies the list in memory, then rewrites the whole file.
 *
 * Used By:
 *   AbstractFileDao (which all File-based DAOs extend)
 *
 * NIO.2 Compliance (PDF Section 5.1):
 *   Uses java.nio.file.Files and java.nio.file.Paths as required.
 */
public class FileUtil {
    public static void appendLine(Path path, String line) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.writeString(path, line + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public static List<String> readAllLines(Path path) throws IOException {
        if (!Files.exists(path)) {
            return Collections.emptyList();
        }
        return Files.readAllLines(path);
    }

    public static void writeAllLines(Path path, List<String> lines) throws IOException {
        Files.write(path, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}