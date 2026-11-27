package util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CSVReaderTest {
    @TempDir
    Path dir;
    private final CSVReader reader = new CSVReader();

    private Path write(String content) throws IOException {
        Path p = dir.resolve("f.csv");
        Files.writeString(p, content);
        return p;
    }

    @Test
    void skipsHeaderAndSplitsColumns() throws IOException {
        List<String[]> rows = reader.readFile(write("id,season\n1,2015\n2,2016\n").toString());
        assertEquals(2, rows.size());
        assertArrayEquals(new String[]{"1", "2015"}, rows.get(0));
    }

    @Test
    void keepsEmptyTrailingColumns() throws IOException {
        List<String[]> rows = reader.readFile(write("a,b,c\n1,,\n").toString());
        assertArrayEquals(new String[]{"1", "", ""}, rows.get(0));
    }

    @Test
    void headerOnlyAndEmptyFileGiveNoRows() throws IOException {
        assertTrue(reader.readFile(write("a,b\n").toString()).isEmpty());
        assertTrue(reader.readFile(write("").toString()).isEmpty());
    }

    @Test
    void missingFileReturnsEmptyListAndReportsError() {
        PrintStream orig = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            assertTrue(reader.readFile(dir.resolve("nope.csv").toString()).isEmpty());
        } finally {
            System.setOut(orig);
        }
        assertTrue(out.toString().contains("Error reading CSV file"));
    }
}
