/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package toysrent;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 *
 * @author Gaudium
 */
/** Tes I/O Stream dan exception. File dibuat di folder sementara yang otomatis dihapus. */
public class DataStorageTest {
    @TempDir
    Path folder;   // folder sementara milik JUnit

    @Test
    void saveThenLoadLevelsGivesSameData() throws Exception {
        List<MembershipLevel> original = List.of(
                new MembershipLevel("Bronze", 0, "Level awal"),
                new MembershipLevel("Silver", 50, "Tarif lebih murah"));
        Path file = folder.resolve("level.csv");
        DataStorage.saveLevels(original, file);
        List<MembershipLevel> loaded = DataStorage.loadLevels(file);
        assertEquals(2, loaded.size());
        assertEquals("Silver", loaded.get(1).getName());
        assertEquals(50, loaded.get(1).getMinPoints());
        assertEquals("Tarif lebih murah", loaded.get(1).getDescription());
    }

    @Test
    void loadingMissingFileThrowsStorageException() {
        assertThrows(StorageException.class, () -> DataStorage.loadLevels(folder.resolve("tidak_ada.csv")));
    }

    @Test
    void nonNumericPointsThrowsStorageException() throws Exception {
        Path file = folder.resolve("rusak.csv");
        Files.writeString(file, "Bronze;abc;Level awal");
        assertThrows(StorageException.class, () -> DataStorage.loadLevels(file));
    }

    @Test
    void lineWithMissingColumnsThrowsStorageException() throws Exception {
        Path file = folder.resolve("kurang.csv");
        Files.writeString(file, "Bronze;0");
        assertThrows(StorageException.class, () -> DataStorage.loadLevels(file));
    }

    @Test
    void negativePointsThrowsStorageException() throws Exception {
        Path file = folder.resolve("negatif.csv");
        Files.writeString(file, "Bronze;-10;Level awal");
        assertThrows(StorageException.class, () -> DataStorage.loadLevels(file));
    }

    @Test
    void chatHistoryIsSavedOneLinePerMessage() throws Exception {
        MembershipLevel bronze = new MembershipLevel("Bronze", 0, "Level awal");
        Admin admin = new Admin("Andi Admin", "andi@toysrent.id", LocalDate.of(1990, 1, 5),
                "1271010501900001", "0811111111", "Medan");
        Member sari = new Member("Sari Penyewa", "sari@mail.com", LocalDate.of(1995, 7, 21),
                "1271012107950003", "0833333333", "Medan", bronze);
        Path file = folder.resolve("chat.txt");
        DataStorage.saveChatHistory(
                List.of(new ChatMessage(sari, admin, "halo admin"), new ChatMessage(admin, sari, "halo juga")), file);
        List<String> lines = Files.readAllLines(file);
        assertEquals(2, lines.size());
        assertTrue(lines.get(0).contains("halo admin"));
        assertTrue(lines.get(1).contains("Andi Admin"));   // nama pengirim ikut tersimpan
    }
}
